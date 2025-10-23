import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../AuthContext";
import { Modal } from "bootstrap";
import "../styles/buttonStyles.css";
import "../styles/elevations.css";
import TripCard from "../components/TripCard";
import TextInput from "../components/TextInput";
const BASE_URL = "http://localhost:8081/api/";

export default function Dashboard() {
  const { user } = useAuth();
  const [trips, setTrips] = useState([]);
<<<<<<< HEAD
  const [newTrip, setNewTrip] = useState({ title: "", imageUrl: "" , date: ""});
=======
  const [newTrip, setNewTrip] = useState({ title: "", imageUrl: "", date: "" });
>>>>>>> origin
  const navigate = useNavigate();

  const fetchTrips = async () => {
    try {
      const response = await fetch(BASE_URL + `trip/user/${user.userId}`, {
        method: "GET",
        headers: { "Content-Type": "application/json" },
      });

      if (response.ok) {
        const data = await response.json();
        console.log(data);
        setTrips(data);
      } else {
        alert("Something went wrong with the request");
      }
    } catch (error) {
      console.log(error);
      alert("Error connecting to server");
    }
  };

  const handleAddTrip = async (e) => {
    e.preventDefault();

    const trip = {
      title: newTrip.title?.trim() || "Untitled Trip",
      imageUrl:
        newTrip.imageUrl && newTrip.imageUrl.trim() !== ""
          ? newTrip.imageUrl.trim()
          : "https://t4.ftcdn.net/jpg/02/47/57/21/360_F_247572130_spoD8QDVMaOJc6oUqOpuHBkfZ1dRkAaT.jpg",
      date: newTrip.date || null,
      userId: user.userId,
    };

    try {
      console.log("Trip being sent:", trip);

      const response = await fetch(BASE_URL + "trip/create", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(trip),
      });

      if (response.ok) {
        const savedTrip = await response.json();
        console.log(savedTrip);
        setTrips([...trips, savedTrip]);
        setNewTrip({ title: "", imageUrl: "", date: "" });
      } else {
        alert("Something went wrong with the request");
      }
    } catch (error) {
      console.log(error);
      alert("Error connecting to server");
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
    <div
      className="container mt-5 pt-5 page-surface"
      style={{ paddingTop: 56 }}
    >
      {/* Header: welcome centered; button placed top-right in header area */}
      <div className="position-relative mb-4" style={{ paddingTop: 6 }}>
        <div className="text-center">
          <h2 className="mb-0">Welcome Back, {user?.username}</h2>
        </div>

        {/* Button appears on the right side of the header; uses absolute positioning on md+ */}
        <div
          className="d-none d-md-block"
          style={{ position: "absolute", right: 0, top: 0 }}
        >
          <button
            className="btn-primary"
            data-bs-toggle="modal"
            data-bs-target="#addTripModal"
            aria-label="Add new trip"
            style={{ minWidth: 120 }}
          >
            New Trip
          </button>
        </div>

        {/* For small screens show the button under the welcome (still visible) */}
        <div className="d-block d-md-none text-center mt-3">
          <button
            className="btn-primary"
            data-bs-toggle="modal"
            data-bs-target="#addTripModal"
            aria-label="Add new trip"
            style={{ minWidth: 140 }}
          >
            NEW TRIP
          </button>
        </div>
      </div>

      {/* Trip Cards (match trip page card styles via TripCard component) */}
      <div className="row">
        {trips.map((trip) => (
          <div
            key={trip.tripId}
            className="col-lg-4 col-md-6 col-sm-12 mb-4"
            onClick={() =>
              navigate(`/trip/${trip.tripId}`, { state: { trip } })
            }
            style={{ cursor: "pointer" }}
          >
            <TripCard {...trip} />
          </div>
        ))}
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
                    label="Trip Title"
                    value={newTrip.title ?? ""}
                    placeholder="Enter title"
                    onChange={setField("title")}
                  />
                </div>

                <div className="mb-3">
                  <TextInput
                    type="text"
                    label="Image URL"
                    value={newTrip.imageUrl ?? ""}
                    placeholder="Enter image url"
                    onChange={setField("imageUrl")}
                  />
                </div>

                <div className="mb-3">
                  <TextInput
                    type="date"
                    label="Trip Date"
                    value={newTrip.date ?? ""}
                    onChange={setField("date")}
                  />
                </div>
              </div>
              <div className="modal-footer">
                <button
                  type="submit"
                  className="btn-primary"
                  data-bs-dismiss="modal"
                >
                  Add Trip
                </button>
                <button
                  type="button"
                  className="btn-secondary"
                  data-bs-dismiss="modal"
                >
                  {" "}
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
}
