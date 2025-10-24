import React, { useState } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import { useAuth } from "../AuthContext";
import { HashLink } from 'react-router-hash-link';
import "../styles/NavBar.css";

export default function Navbar() {

  const { user, signOut } = useAuth();
  const isAuthenticated = !!user;
  const navigate = useNavigate()
  const location = useLocation();
  const isHome = location.pathname === "/";
  const collapseId = "tripsyncNavbarCollapse";
  const [isOpen, setIsOpen] = useState(false);

  React.useEffect(() => {
    try {
      document.body.classList.toggle('nav-open', isOpen);
    } catch (e) {
    }
    return () => {
      try { document.body.classList.remove('nav-open'); } catch (e) {}
    };
  }, [isOpen]);

  const handleLogout = () => {
    signOut()
    navigate("/")
  }

  const scrollToCenter = (el) => {
    const y = el.getBoundingClientRect().top + window.scrollY;
    const yOffset = window.innerHeight / 3 - el.offsetHeight / 2;
    window.scrollTo({ top: y - yOffset, behavior: 'smooth' });
  };

  return (
  <nav className={`navbar navbar-expand-lg ${isHome ? 'navbar-dark' : 'navbar-light'} bg-transparent fixed-top app-navbar ${isHome ? 'home-white' : ''}`}>
      <div className="container-fluid">
      {isAuthenticated ? (<Link className="navbar-brand" to="/">🌏TripSync</Link>) : ((<Link className="navbar-brand" to="/" style={{ color: "#ffffff" }}>🌏TripSync</Link>))}
        {/* Toggler for mobile (controlled by React to ensure toggle closes when clicked) */}
        <button
          className="navbar-toggler"
          type="button"
          aria-controls={collapseId}
          aria-expanded={isOpen}
          aria-label="Toggle navigation"
          onClick={() => setIsOpen((v) => !v)}
        >
          <span></span>
          <span></span>
          <span></span>
        </button>

        <div className={`collapse navbar-collapse ${isOpen ? 'show' : ''}`} id={collapseId}>
          <ul className="navbar-nav ms-auto">
            {isAuthenticated ? (
              <>
                <li className="nav-item">
                  <Link className="nav-link" to="/dashboard" onClick={() => setIsOpen(false)}>Dashboard</Link>
                </li>
                <li className="nav-item">
                  <Link className="nav-link" to="/profile" onClick={() => setIsOpen(false)}>Profile</Link>
                </li>
                <li className="nav-item">
                  <button className="btn btn-outline-black ms-2" onClick={() => { handleLogout(); setIsOpen(false); }}>
                    Logout
                  </button>
                </li>
              </>
            ) : (
              <>
                <li className="nav-item">
                  <HashLink className="nav-link" smooth to="/#features" scroll={scrollToCenter} style={{ color: "#ffffff" }} onClick={() => setIsOpen(false)}>Features</HashLink>
                </li>
                <li className="nav-item">
                  <Link className="nav-link" to="/signin" style={{ color: "#ffffff" }} onClick={() => setIsOpen(false)}>Sign In</Link>
                </li>
                <li className="nav-item">
                  <Link className="nav-link" to="/signup" style={{ color: "#ffffff" }} onClick={() => setIsOpen(false)}>Sign Up</Link>
                </li>
              </>
            )}
          </ul>
        </div>
      </div>
    </nav>
  );
}