import React, { useState } from "react";
import "../styles/signin.css";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../AuthContext";

export default function Signin() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const { signIn } = useAuth();
  const navigate = useNavigate();

  const onSubmit = async (e) => {
    e.preventDefault();

    try {
      const response = await fetch("http://localhost:8081/api/users/signin", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password }),
      });

      if (response.ok) {
        const data = await response.json();
        signIn(data);
        // console.log("Signed in:", data);
        navigate("/dashboard");
        // alert(`Welcome, ${data.username}!`);
      } else {
        const errorData = await response.json();
        alert(errorData.message || "Invalid email or password");
      }
    } catch (err) {
      console.error(err);
      alert("Error connecting to server");
    }
  };

  return (
    <div className="signin-page">
      <div className="signin-card">
        <div className="signin-head">
          <h1>Welcome back</h1>
          <p>Please enter your details</p>
        </div>

        <form className="signin-form" onSubmit={onSubmit}>
          <label className="label" htmlFor="email">
            Email address
          </label>
          <input
            id="email"
            type="email"
            className="input"
            placeholder="you@example.com"
            autoComplete="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />

          <label className="label" htmlFor="password">
            Password
          </label>
          <div className="input-wrapper">
            <input
              id="password"
              type={showPassword ? "text" : "password"}
              className="input"
              placeholder="••••••••"
              autoComplete="current-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
            <button
              type="button"
              className="toggle-visibility"
              onClick={() => setShowPassword(!showPassword)}
            >
              {showPassword ? (
                // eye open
                <svg
                  xmlns="http://www.w3.org/2000/svg"
                  className="icon-eye"
                  fill="none"
                  viewBox="0 0 24 24"
                  stroke="currentColor"
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth="2"
                    d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                  />
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth="2"
                    d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"
                  />
                </svg>
              ) : (
                // open closed
                <svg
                  xmlns="http://www.w3.org/2000/svg"
                  className="icon-eye"
                  fill="none"
                  viewBox="0 0 24 24"
                  stroke="currentColor"
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth="2"
                    d="M13.875 18.825A10.05 10.05 0 0112 19c-7 0-11-7-11-7a21.18 21.18 0 015.49-5.926m4.44-2.322A10.05 10.05 0 0112 5c7 0 11 7 11 7a21.18 21.18 0 01-2.293 3.187M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                  />
                  <line
                    x1="3"
                    y1="3"
                    x2="21"
                    y2="21"
                    stroke="currentColor"
                    strokeWidth="2"
                  />
                </svg>
              )}
            </button>
          </div>

          <div className="forgot-password">
            <Link className="link" to="/forgot">
              Forgot password?
            </Link>
          </div>

          <button type="submit" className="btn-primary">
            Sign in
          </button>
        </form>

        <p className="signup">
          Don’t have an account?{" "}
          <Link className="link" to="/signup">
            Sign up
          </Link>
        </p>
      </div>
    </div>
  );
}
