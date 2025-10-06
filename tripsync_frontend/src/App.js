import React from "react";
import { BrowserRouter as Router, Routes, Route, Link, BrowserRouter } from "react-router-dom";

import Home from "./pages/Home";
import Test from "./test";
import Signin from "./pages/Signin";
import Dashboard from "./pages/Dashboard";
import Profile from "./pages/Profile";
import Trip from "./pages/Trip";
import Calendar from "./pages/Calendar";

import Navbar from "./components/NavBar";
import Signup from "./pages/Signup";
import ProtectedRoute from "./ProtectedRoute";


export default function App() {
  return (
      <>
      <Navbar/>
      <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/signin" element={<Signin />} />
          <Route path="/signup" element={<Signup />} />
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/profile" element={<Profile />} />
          <Route path="/trip" element={<Trip />} />
          <Route path="/calendar" element={<Calendar />} />
          {/* <Route path="/" element={<Test />} /> */}
        </Routes>
      </>
  );
}