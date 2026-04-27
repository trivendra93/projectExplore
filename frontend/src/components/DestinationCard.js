import React from 'react';
import { Link } from 'react-router-dom';
import './DestinationCard.css';

const FALLBACK = 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=600&q=80';

export default function DestinationCard({ destination, onWishlist, wishlisted }) {
    const { id, name, country, imageUrl, avgCostPerDay, currency = 'USD', rating, tags, isTrending } = destination;
    const tagList = tags ? tags.split(',').slice(0, 3) : [];

    return (
        <div className="dest-card card">
            <div className="dest-img-wrap">
                <img src={imageUrl || FALLBACK} alt={name} className="dest-img"
                    onError={(e) => { e.target.src = FALLBACK; }} />
                {isTrending && <span className="trending-badge">Trending</span>}
                {onWishlist && (
                    <button className={`wish-btn ${wishlisted ? 'wishlisted' : ''}`}
                        onClick={(e) => { e.preventDefault(); onWishlist(id); }}
                        title={wishlisted ? 'Remove from wishlist' : 'Add to wishlist'}>
                        {wishlisted ? '♥' : '♡'}
                    </button>
                )}
            </div>
            <div className="dest-body">
                <div className="dest-meta">
                    <span className="dest-country">{country}</span>
                    {rating > 0 && (
                        <span className="dest-rating stars">{'★'.repeat(Math.round(rating))} {rating.toFixed(1)}</span>
                    )}
                </div>
                <h3 className="dest-name">{name}</h3>
                <div className="dest-tags">
                    {tagList.map(t => (
                        <span key={t} className="badge badge-primary">{t.trim()}</span>
                    ))}
                </div>
                <div className="dest-footer">
                    <span className="dest-price">
                        <strong>${avgCostPerDay}</strong>
                        <small> / day</small>
                    </span>
                    <Link to={`/destinations/${id}`} className="btn btn-primary btn-sm">View →</Link>
                </div>
            </div>
        </div>
    );
}