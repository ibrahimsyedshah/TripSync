import React from "react";
import { BrowserRouter as Router, Routes, Route, Link } from "react-router-dom";

import Home from "./pages/Home";
import Test from "./test";
import Signin from "./pages/Signin";
import Signup from "./pages/Signup";
import ForgotPassword from "./pages/ForgotPassword";
import Dashboard from "./pages/Dashboard";
import Profile from "./pages/Profile";
import Trip from "./pages/Trip";
import Calendar from "./pages/Calendar";

import Navbar from "./components/NavBar";

export default function App() {
  return (
    <Router>
      <nav>
        <Link to="/home">Home</Link> |{" "}
        <Link to="/signin">Sign In</Link> |{" "}
        <Link to="/signup">Sign Up</Link> |{" "}
        <Link to="/dashboard">Dashboard</Link> |{" "}
        <Link to="/profile">Profile</Link> |{" "}
        <Link to="/trip">Trip</Link> |{" "}
        <Link to="/calendar">Calendar</Link> |{" "}
        <Link to="/">Test</Link>
        
      </nav>

      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/signin" element={<Signin />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/forgot" element={<ForgotPassword />} />
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/profile" element={<Profile />} />
        <Route path="/trip" element={<Trip />} />
        <Route path="/calendar" element={<Calendar />} />
        {/* <Route path="/" element={<Test />} /> */}
      </Routes>

    </Router>
  );
}