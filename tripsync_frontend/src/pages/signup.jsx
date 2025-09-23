import React, { useState } from "react";
import "../signup.css";
import { Link } from "react-router-dom";

export default function Signup() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [error, setError] = useState("");

  const onSubmit = async (e) => {
    e.preventDefault();

    if (password !== confirmPassword) {
      setError("Passwords do not match");
      return;
    }
    setError("");

    try {
      const response = await fetch("http://localhost:8081/api/users/signup", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password }),
      });

      if (response.ok) {
        alert("Account created! You can now sign in.");
      } else {
        const data = await response.json();
        alert(data.message || "Something went wrong");
      }
    } catch (error) {
      console.error(error);
      alert("Error connecting to server");
    }
  };

  return (
    <div className="signup-page">
      <div className="signup-card">
        <div className="signup-head">
          <h1>Create an account</h1>
          <p>Enter your details to get started</p>
        </div>

        <form className="signup-form" onSubmit={onSubmit}>
          <label className="label" htmlFor="email">Email address</label>
          <input
            id="email"
            type="email"
            className="input"
            placeholder="you@example.com"
            autoComplete="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />

          <label className="label" htmlFor="password">Password</label>
          <div className="input-wrapper">
            <input
              id="password"
              type={showPassword ? "text" : "password"}
              className="input"
              placeholder="••••••••"
              autoComplete="new-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
            <button
              type="button"
              className="toggle-visibility"
              onClick={() => setShowPassword(!showPassword)}
            >
              {showPassword ? (
                // eye open (password visible)
                <svg xmlns="http://www.w3.org/2000/svg" className="icon-eye" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2"
                    d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2"
                    d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                </svg>
              ) : (
                // eye closed (password hidden)
                <svg xmlns="http://www.w3.org/2000/svg" className="icon-eye" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2"
                    d="M13.875 18.825A10.05 10.05 0 0112 19c-7 0-11-7-11-7a21.18 21.18 0 015.49-5.926m4.44-2.322A10.05 10.05 0 0112 5c7 0 11 7 11 7a21.18 21.18 0 01-2.293 3.187M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                  <line x1="3" y1="3" x2="21" y2="21" stroke="currentColor" strokeWidth="2"/>
                </svg>
              )}
            </button>
          </div>

          <label className="label" htmlFor="confirmPassword">Confirm Password</label>
          <div className="input-wrapper">
            <input
              id="confirmPassword"
              type={showConfirmPassword ? "text" : "password"}
              className="input"
              placeholder="••••••••"
              autoComplete="new-password"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
            />
            <button
              type="button"
              className="toggle-visibility"
              onClick={() => setShowConfirmPassword(!showConfirmPassword)}
            >
              {showConfirmPassword ? (
                // eye open (password visible)
                <svg xmlns="http://www.w3.org/2000/svg" className="icon-eye" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2"
                    d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2"
                    d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                </svg>
              ) : (
                // eye closed (password hidden)
                <svg xmlns="http://www.w3.org/2000/svg" className="icon-eye" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2"
                    d="M13.875 18.825A10.05 10.05 0 0112 19c-7 0-11-7-11-7a21.18 21.18 0 015.49-5.926m4.44-2.322A10.05 10.05 0 0112 5c7 0 11 7 11 7a21.18 21.18 0 01-2.293 3.187M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                  <line x1="3" y1="3" x2="21" y2="21" stroke="currentColor" strokeWidth="2"/>
                </svg>
              )}
            </button>
          </div>

          {/* inline error if passwords don't match */}
          {error && <p className="error-text">{error}</p>}

          <button type="submit" className="btn-primary">
            Sign Up
          </button>
        </form>

        <p className="signin-link">
          Already have an account?{" "}
          <Link className="link" to="/signin">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
