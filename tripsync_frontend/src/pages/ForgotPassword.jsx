import React, { useState } from "react";
import "../styles/forgot.css";
import { Link } from "react-router-dom";

const BASE_URL = "http://localhost:8081/api/"

export default function ForgotPassword() {

  const [email, setEmail] = useState("");

  const onSubmit = async (e) => {
    e.preventDefault();
    try {
      const res = await fetch(BASE_URL + "users/forgot", {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email })
      });
      if (res.ok) {
        alert("A password reset link has successfully been sent to your account (Backend console for developers).")
      } else {
        alert('Failed to reset password. Please try again.');
      }
    } catch (err) {
      alert('An error occurred.');
    }
    setEmail("");
  };

  return (
    <div className="forgot-page">
      <div className="forgot-card">
        <div className="forgot-head">
          <h1>Forgot your password?</h1>
          <p>Enter your email and we’ll send you reset instructions.</p>
        </div>

        <form className="forgot-form" onSubmit={onSubmit}>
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

          <button type="submit" className="btn-primary">
            Reset Password
          </button>
        </form>

        <p className="back-link">
          Remembered your password?{" "}
          <Link className="link" to="/signin">Sign in</Link>
        </p>
      </div>
    </div>
  );
}
