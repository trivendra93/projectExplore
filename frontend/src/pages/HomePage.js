import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { destinationAPI, wishlistAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import DestinationCard from '../components/DestinationCard';
import './HomePage.css';

export default function HomePage() {
    const { user } = useAuth();
    const navigate = useNavigate();
    const [trending, setTrending] = useState([]);
    const [topRated, setTopRated] = useState([]);
    const [wishlisted, setWishlisted] = useState(new Set());
    const [search, setSearch] = useState('');
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        Promise.all([
            destinationAPI.getTrending(),
            destinationAPI.getTopRated(),
        ]).then(([t, r]) => {
            setTrending(t.data);
            setTopRated(r.data);
        }).finally(() => setLoading(false));

        if (user) {
            wishlistAPI.get().then(res => {
                setWishlisted(new Set(res.data.map(w => w.destination?.id)));
            }).catch(() => { });
        }
    }, [user]);

    const handleSearch = (e) => {
        e.preventDefault();
        if (search.trim()) navigate(`/explore?q=${encodeURIComponent(search)}`);
    };

    const toggleWishlist = async (destId) => {
        if (!user) { navigate('/login'); return; }
        try {
            if (wishlisted.has(destId)) {
                await wishlistAPI.remove(destId);
                setWishlisted(prev => { const s = new Set(prev); s.delete(destId); return s; });
            } else {
                await wishlistAPI.add(destId);
                setWishlisted(prev => new Set(prev).add(destId));
            }
        } catch { }
    };

    return (
        <div className="home-page">
            {/* ── Hero ─────────────────────────────────────────── */}
            <section className="hero" style={{ backgroundImage: `url(${process.env.PUBLIC_URL}/tbackgroung.jpg)` }}>
                <div className="hero-overlay" />
                <div className="hero-content container">
                    <p className="hero-eyebrow">AI-Powered Travel Planning</p>
                    <h1 className="hero-title">
                        Discover Your Next<br />
                        <span className="hero-accent">Dream Destination</span>
                    </h1>
                    <p className="hero-sub">
                        Personalised recommendations, smart itineraries and an AI travel assistant —
                        all in one place.
                    </p>
                    <form className="hero-search" onSubmit={handleSearch}>
                        <input
                            type="text" className="search-input"
                            placeholder="Search destinations, countries, experiences..."
                            value={search} onChange={e => setSearch(e.target.value)}
                        />
                        <button type="submit" className="btn btn-accent btn-lg">Search</button>
                    </form>
                    <div className="hero-cta">
                        <Link to="/explore" className="btn btn-outline btn-lg" style={{ color: '#fff', borderColor: 'rgba(255,255,255,0.6)' }}>
                            Browse All Destinations
                        </Link>
                        {user && (
                            <Link to="/chat" className="btn btn-lg" style={{ background: 'rgba(255,255,255,0.15)', color: '#fff', border: '1.5px solid rgba(255,255,255,0.4)' }}>
                                Chat with AI ✦
                            </Link>
                        )}
                    </div>
                </div>
            </section>

            {/* ── Stats bar ────────────────────────────────────── */}
            <section className="stats-bar">
                <div className="container stats-inner">
                    {[['500+', 'Destinations'], ['50K+', 'Happy Travellers'], ['98%', 'Satisfaction Rate'], ['24/7', 'AI Support']].map(([n, l]) => (
                        <div key={l} className="stat-item">
                            <span className="stat-num">{n}</span>
                            <span className="stat-label">{l}</span>
                        </div>
                    ))}
                </div>
            </section>

            {/* ── Trending ──────────────────────────────────────── */}
            <section className="section container">
                <div className="section-head">
                    <h2>Trending Right Now</h2>
                    <Link to="/explore" className="see-all">See all →</Link>
                </div>
                {loading ? <div className="spinner-wrap"><div className="spinner" /></div> : (
                    <div className="grid-3">
                        {trending.slice(0, 6).map(d => (
                            <DestinationCard key={d.id} destination={d}
                                onWishlist={toggleWishlist} wishlisted={wishlisted.has(d.id)} />
                        ))}
                    </div>
                )}
            </section>

            {/* ── Top rated ─────────────────────────────────────── */}
            <section className="section top-rated-section">
                <div className="container">
                    <div className="section-head">
                        <h2>Top Rated Destinations</h2>
                        <Link to="/explore" className="see-all">See all →</Link>
                    </div>
                    <div className="grid-4">
                        {topRated.slice(0, 4).map(d => (
                            <DestinationCard key={d.id} destination={d}
                                onWishlist={toggleWishlist} wishlisted={wishlisted.has(d.id)} />
                        ))}
                    </div>
                </div>
            </section>

            {/* ── AI Promo banner ───────────────────────────────── */}
            <section className="ai-banner section">
                <div className="container ai-banner-inner">
                    <div className="ai-banner-text">
                        <h2>Your AI Travel Assistant</h2>
                        <p>
                            Tell our AI what kind of trip you dream of — budget, interests, duration.
                            It recommends destinations, builds your itinerary and answers every travel question.
                        </p>
                        <Link to={user ? '/chat' : '/register'} className="btn btn-accent btn-lg">
                            {user ? 'Start Chatting →' : 'Get Started Free →'}
                        </Link>
                    </div>
                    <div className="ai-banner-graphic">
                        <div className="chat-bubble bot">Where would you like to go? ✦</div>
                        <div className="chat-bubble user">Bali, budget $50/day, 7 days!</div>
                        <div className="chat-bubble bot">Perfect! I found 3 great options in Bali under $50/day…</div>
                    </div>
                </div>
            </section>
        </div>
    );
}