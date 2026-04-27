import React, { useState } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Navbar.css';

export default function Navbar() {
    const { user, logout } = useAuth();
    const navigate = useNavigate();
    const location = useLocation();
    const [menuOpen, setMenuOpen] = useState(false);

    const handleLogout = () => { logout(); navigate('/'); };
    const isActive = (path) => location.pathname === path ? 'active' : '';

    return (
        <nav className="navbar">
            <div className="nav-inner container">
                <Link to="/" className="nav-logo">
                    <span className="logo-icon">✦</span> ExploreEasy
                </Link>

                <div className={`nav-links ${menuOpen ? 'open' : ''}`}>
                    <Link to="/" className={`nav-link ${isActive('/')}`} onClick={() => setMenuOpen(false)}>Home</Link>
                    <Link to="/explore" className={`nav-link ${isActive('/explore')}`} onClick={() => setMenuOpen(false)}>Explore</Link>
                    {user && (
                        <>
                            <Link to="/my-trips" className={`nav-link ${isActive('/my-trips')}`} onClick={() => setMenuOpen(false)}>My Trips</Link>
                            <Link to="/wishlist" className={`nav-link ${isActive('/wishlist')}`} onClick={() => setMenuOpen(false)}>Wishlist</Link>
                            <Link to="/chat" className={`nav-link ${isActive('/chat')}`} onClick={() => setMenuOpen(false)}>AI Chat</Link>
                        </>
                    )}
                </div>

                <div className="nav-actions">
                    {user ? (
                        <div className="nav-user">
                            <Link to="/profile" className="user-avatar" title={user.name}>
                                {user.name?.charAt(0).toUpperCase()}
                            </Link>
                            <button className="btn btn-outline btn-sm" onClick={handleLogout}>Logout</button>
                        </div>
                    ) : (
                        <div className="nav-auth">
                            <Link to="/login" className="btn btn-outline btn-sm">Login</Link>
                            <Link to="/register" className="btn btn-primary btn-sm">Sign Up</Link>
                        </div>
                    )}
                    <button className="hamburger" onClick={() => setMenuOpen(!menuOpen)}>
                        <span /><span /><span />
                    </button>
                </div>
            </div>
        </nav>
    );
}