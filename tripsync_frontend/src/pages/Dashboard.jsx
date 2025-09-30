import React, { useState } from "react";
import { useAuth } from "../AuthContext";
import { Modal } from "bootstrap";
import TripCard from "../components/TripCard";
import TextInput from "../components/TextInput";

export default function Dashboard() {
  const { user } = useAuth();

  const [trips, setTrips] = useState([
    {
      id: 1,
      title: "Thailand",
      date: "JUNE 2025",
      imageUrl: "https://images.unsplash.com/photo-1519451241324-20b4ea2c4220?q=80&w=1740&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D",
    },
    {
      id: 2,
      title: "America",
      date: "DECEMBER 2025",
      imageUrl: "https://images.unsplash.com/photo-1519451241324-20b4ea2c4220?q=80&w=1740&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D",
    },
  ]);

  const [newTrip, setNewTrip] = useState({ title: "", imageUrl: "" });

  const handleAddTrip = (e) => {
    e.preventDefault();

    const trip = {
      id: trips.length + 1,
      title: newTrip.title,
      date: newTrip.date || "TBA",
      imageUrl: newTrip.imageUrl,
    };

    setTrips([...trips, trip]);
    setNewTrip({ title: "", imageUrl: "" });

    // close modal
    const el = document.getElementById("addTripModal");
    const bsModal = Modal.getInstance(el) || new Modal(el);
    bsModal.hide();
  };

  const setField = (key) => (val) => {
    setNewTrip((prev) => ({ ...prev, [key]: val }));
  };

  return (
    <div className="container mt-5 pt-5">
      {/* Welcome Section */}
      <div className="text-center mb-4">
        <h2>Welcome Back, {user?.username}</h2>
      </div>

      {/* Trip Cards */}
      <div className="row">
        {trips.map((trip) => (
          <TripCard {...trip} />
        ))}
      </div>

      {/* New Trip Button */}
      <div className="text-center mt-4">
        <button className="btn btn-primary px-4" data-bs-toggle="modal" data-bs-target="#addTripModal">NEW TRIP</button>
      </div>

      {/* Modal */}
      <div
        className="modal fade"
        id="addTripModal"
        tabIndex="-1"
        aria-hidden="true"
      >
        <div className="modal-dialog">
          <div className="modal-content">
            <form onSubmit={handleAddTrip}>
              <div className="modal-header">
                <h5 className="modal-title">Add New Trip</h5>
                <button
                  type="button"
                  className="btn-close"
                  data-bs-dismiss="modal"
                  aria-label="Close"
                ></button>
              </div>

              <div className="modal-body">
                <div className="mb-3">
                  <TextInput
                  type="text"
                  label="Trip title"
                  value={newTrip.title ?? ""}
                  placeholder="Enter title"
                  onChange={setField("title")} />
                </div>

                <div className="mb-3">
                  <TextInput
                  type="text"
                  label="Image URL"
                  value={newTrip.imageUrl ?? ""}
                  placeholder="Enter image url"
                  onChange={setField("imageUrl")} />
                </div>

                <div className="mb-3">
                  <TextInput
                  type="date"
                  label="Trip Date"
                  value={newTrip.date ?? ""}
                  onChange={setField("date")} />
                </div>

              </div>
              <div className="modal-footer">
                <button type="submit" className="btn btn-primary" data-bs-dismiss="modal">Add Trip</button>
                <button type="button" className="btn btn-secondary" data-bs-dismiss="modal"> Cancel</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
}