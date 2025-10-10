import React from "react";
import "../styles/elevations.css";

export default function TripDashboard({ trip, tripMembers, activities, totalExpenses }) {
    return (
        <div className="card mb-4 elev-1 position-relative">
            <button
                className="btn btn-primary position-absolute"
                style={{ top: "10px", right: "10px" }}
                onClick={() => alert("To be implemented")}
                >
                Share
            </button>
            <div className="card-body">
                <p><strong>Date:</strong> {trip?.date || "TBA"}</p>
                <p><strong>Your Role:</strong> {trip?.role || "Not a member"}</p>
                <p><strong>Group Members:</strong></p>
                <ul>
                    {tripMembers.map(m => (
                        <li key={m.userId}>{m.username} ({m.role})</li>
                    ))}
                </ul>
                <p><strong>Total Activities:</strong> {activities.length}</p>
                <p><strong>Total Expenses:</strong> ${totalExpenses || 0}</p>
            </div>
        </div>
    );
}