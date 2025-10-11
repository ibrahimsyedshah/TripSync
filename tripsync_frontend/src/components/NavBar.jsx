import React, { useState } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import { useAuth } from "../AuthContext";
import "../styles/NavBar.css";

export default function Navbar() {

  const { user, signOut } = useAuth();
  const isAuthenticated = !!user;
  const navigate = useNavigate()
  const location = useLocation();
  const isHome = location.pathname === "/";

  const handleLogout = () => {
    signOut()
    navigate("/")
  }

  return (
  <nav className={`navbar navbar-expand-lg navbar-light bg-transparent fixed-top app-navbar ${isHome ? 'home-white' : ''}`}>
      <div className="container-fluid">
  {isAuthenticated ? (<Link className="navbar-brand" to="/">🌏TripSync</Link>) : ((<Link className="navbar-brand" to="/" style={{ color: "#ffffff" }}>🌏TripSync</Link>))}
        <div className="collapse navbar-collapse">
          <ul className="navbar-nav ms-auto">
            {isAuthenticated ? (
              <>
                <li className="nav-item">
                  <Link className="nav-link" to="/dashboard">Dashboard</Link>
                </li>
                <li className="nav-item">
                  <Link className="nav-link" to="/profile">Profile</Link>
                </li>
                <li className="nav-item">
                  <button className="btn btn-outline-black ms-2" onClick={handleLogout}>
                    Logout
                  </button>
                </li>
              </>
            ) : (
              <>
                <li className="nav-item">
                  <Link className="nav-link" to="/features" style={{ color: "#ffffff" }}>Features</Link>
                </li>
                <li className="nav-item">
                  <Link className="nav-link" to="/signin" style={{ color: "#ffffff" }}>Sign In</Link>
                </li>
                <li className="nav-item">
                  <Link className="nav-link" to="/signup" style={{ color: "#ffffff" }}>Sign Up</Link>
                </li>
              </>
            )}
          </ul>
        </div>
      </div>
    </nav>
  );
}