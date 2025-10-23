import React, { useEffect } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../AuthContext";
const images = require.context("../assets", false, /\.(png|jpe?g|svg)$/);

export default function Home() {
  const { user } = useAuth()
  const navigate = useNavigate()

  useEffect(() => {
    if (user) {
      navigate("/dashboard")
    }
  }, [user, navigate])

  return (
    <div className="w-100 home-page">
      <img
        src={images("./kayaking.jpg")}
        alt="Mountain"
        className="w-100"
        style={{ display: "block" }}
      />
      <div
        className="position-absolute top-50 start-50 translate-middle text-center text-white"
        style={{ padding: "0 1rem" }}>
  <h1 className="fw-bold" style={{ fontSize: "clamp(40px,9vw,96px)" }}>TripSync</h1>
        <p style={{ fontSize: "clamp(16px,3vw,28px)" }}>Dream. Plan. Sync.</p>
  <Link to="/signup" className="btn-primary btn-lg fw-bold rounded-pill" style={{ textDecoration: 'none' }}>
          PLAN YOUR TRIP
        </Link>
      </div>

      <section className="container-fluid p-0">
        <div className="row g-0">
          {/* Left column: image */}
          <div className="col-md-6">
            <img
              src={images("./venice.jpg")}
              alt="Venice canal"
              className="img-fluid w-100 h-100"
              style={{ objectFit: "cover", minHeight: "100%" }}
            />
          </div>

          {/* Right column: text */}
          <div
            className="col-md-6 d-flex flex-column justify-content-center align-items-start p-5"
            style={{ backgroundColor: "#34a9ff", color: "black", minHeight: "100%"}}>
            <h2 className="mb-4 fw-bold" id="features">Features</h2>

            <p className="d-flex align-items-center mb-3">
              <img src={images("./editnote.png")} alt="Edit icon" width="24" height="24" className="me-2" />
              Real-time Itinerary Editing
            </p>

            <p className="d-flex align-items-center mb-3">
              <img src={images("./moneybag.png")} alt="Money icon" width="24" height="24" className="me-2" />
              Easy Cost Splitting
            </p>

            <p className="d-flex align-items-center mb-4">
              <img src={images("./calendar.png")} alt="Calendar icon" width="24" height="24" className="me-2" />
              One-Click Calendar Export
            </p>

            <Link to="/signup" className="btn btn-light rounded-pill fw-bold mt-4 px-4 py-2">
              SIGN ME UP
            </Link>
          </div>
        </div>
      </section>

      <section
      className="d-flex align-items-center text-white"
      style={{
        minHeight: "60vh",
        backgroundImage: `url(${images("./skyline.jpg")})`, 
        backgroundSize: "cover",
        backgroundPosition: "center",
        backgroundRepeat: "no-repeat",
      }}>
        <div className="container-fluid">
          <div className="row g-0 align-items-center">
            {/* Left: headline */}
            <div className="col-lg-6 px-4 px-lg-5">
              <h1
                style={{
                  fontWeight: 700,
                  lineHeight: "1.05",
                  fontSize: "clamp(32px, 6vw, 64px)",
                  textShadow: "0 2px 16px rgba(0,0,0,0.35)",
                  margin: 0,
                }}
              >
                Your journey,<br />
                your crew,<br />
                always in sync!
              </h1>
            </div>

            {/* Right: contact card */}
            <div className="col-lg-6 d-flex justify-content-lg-start justify-content-center mt-4 mt-lg-0 px-4 px-lg-5">
              <div
                style={{
                  background: "#fff",
                  color: "#111",
                  borderRadius: "8px",
                  padding: "28px 32px",
                  maxWidth: "460px",
                  width: "100%",
                  boxShadow: "0 10px 30px rgba(0,0,0,0.15)",
                }}
              >
                <p style={{ marginBottom: "0.5rem" }}>connect with us</p>
                <p style={{ marginBottom: "0.5rem" }}>
                  Instagram | Facebook | LinkedIn
                </p>
                <p style={{ marginBottom: 0, fontWeight: "bold" }}>
                  <a href="mailto:contact@tripsync.com" style={{ color: "#111", textDecoration: "none" }}>
                    contact@tripsync.com
                  </a>
                </p>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>
  )
}