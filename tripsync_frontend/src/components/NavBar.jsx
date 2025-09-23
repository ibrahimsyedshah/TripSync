import React, { useState } from "react";
import { Link } from "react-router-dom";

export default function Navbar({ isAuthenticated, onLogout }) {
  return (
    <nav className="navbar navbar-expand-lg navbar-light bg-transparent fixed-top">
      <div className="container-fluid">
        {isAuthenticated ? (<Link className="navbar-brand" to="/">TripSync</Link>) : ((<Link className="navbar-brand" to="/" style={{ color: "#ffffff" }}>TripSync</Link>))}
        <div className="collapse navbar-collapse">
          <ul className="navbar-nav ms-auto">
            {isAuthenticated ? (
              <>
                <li className="nav-item">
                  <Link className="nav-link" to="/dashboard">Dashboard</Link>
                </li>
                <li className="nav-item">
                  <Link className="nav-link" to="/trips">Trips</Link>
                </li>
                <li className="nav-item">
                  <Link className="nav-link" to="/profile">Profile</Link>
                </li>
                <li className="nav-item">
                  <button className="btn btn-outline-light ms-2" onClick={onLogout}>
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