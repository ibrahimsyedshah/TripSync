import React, { useState } from "react";
import "../forgot.css";
import { Link } from "react-router-dom";

export default function ForgotPassword() {
  const [email, setEmail] = useState("");
  const [message, setMessage] = useState("");

  const onSubmit = (e) => {
    e.preventDefault();
    // TODO: backend call
    setMessage(
      "If this email is registered, password reset instructions have been sent."
    );
    setEmail(""); // clear field after submission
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

        {message && <div className="success-message">{message}</div>}

        <p className="back-link">
          Remembered your password?{" "}
          <Link className="link" to="/signin">Sign in</Link>
        </p>
      </div>
    </div>
  );
}
