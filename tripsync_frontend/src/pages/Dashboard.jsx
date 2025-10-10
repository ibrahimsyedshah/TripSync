import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../AuthContext";
import { Modal } from "bootstrap";
import TripCard from "../components/TripCard";
import TextInput from "../components/TextInput";
const BASE_URL = "http://localhost:8081/api/"

export default function Dashboard() {
  const { user } = useAuth();
  const [trips, setTrips] = useState([]);
  const [newTrip, setNewTrip] = useState({ title: "", imageUrl: "" });
  const navigate = useNavigate();

  const fetchTrips = async () => {
    try {
      const response = await fetch(BASE_URL + `trip/user/${user.userId}`, {
        method: "GET",
        headers: { "Content-Type": "application/json" }});

      if (response.ok) {
        const data = await response.json()
        console.log(data)
        setTrips(data);
      } else {
        alert("Something went wrong with the request");
      }
    }
    catch (error) {
      console.log(error)
      alert("Error connecting to server")
    }
  }

  const handleAddTrip = async (e) => {
    e.preventDefault();

    const trip = {
      title: newTrip.title,
      imageUrl: newTrip.imageUrl,
      userId: user.userId
    };

    try {
      const response = await fetch(BASE_URL + "trip/create", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(trip)});

      if (response.ok) {
        const data = await response.json()
        console.log(data)
        trip.tripId = data.tripId
        setTrips([...trips, trip]);
        setNewTrip({ title: "", imageUrl: "" });
      } else {
        alert("Something went wrong with the request");
      }
    }
    catch (error) {
      console.log(error)
      alert("Error connecting to server")
    }

    // close modal
    const el = document.getElementById("addTripModal");
    const bsModal = Modal.getInstance(el) || new Modal(el);
    bsModal.hide();
  };

  const setField = (key) => (val) => {
    setNewTrip((prev) => ({ ...prev, [key]: val }));
  };

  useEffect(() => {
    console.log("Current user:", user);
    if (user?.userId) {
      fetchTrips();
    }

  }, [user]);

  return (
    <div className="container mt-5 pt-5">
      {/* Welcome Section */}
      <div className="text-center mb-4">
        <h2>Welcome Back, {user?.username}</h2>
      </div>

      {/* Trip Cards */}
      <div className="row">
        {trips.map((trip) => (
            <div
              key={trip.tripId}
              className="col-md-4 col-sm-6 mb-4"
              onClick={() => navigate(`/trip/${trip.tripId}`, {state: {trip}})}
              style={{cursor: "pointer"}}
            >
              <TripCard  {...trip} />
            </div>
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