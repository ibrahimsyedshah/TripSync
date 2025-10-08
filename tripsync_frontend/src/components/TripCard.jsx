import React from "react";
import dateToString from "../utils/DateFormatter";

export default function TripCard(trip) {
    return(
        <div className="card shadow-sm border-0 h-100">
          <img
            src={trip.imageUrl}
            className="card-img-top img-fluid"
            alt={trip.title}
          />
          <div className="card-body">
            <h5 className="card-title">{trip.title}</h5>
            <p className="fw-bold">{dateToString(trip.date) || "TBA"}</p>
            <p className="text-muted">Itinerary | Expenses | Calendar</p>
            <span
                className={`badge ${trip.role === "admin" ? "bg-primary" : "bg-secondary"}`}
            >
                {trip.role === "admin" ? "Admin" : "Member"}
            </span>
          </div>
        </div>
    )
}