import React, { useState } from "react";

const BASE_URL = "http://localhost:8081/api";

export default function Itineraries({ activities, tripId, setActivities, triggerCalendarRefresh }) {

  const handleDelete = async (activityId) => {
    const confirm = window.confirm("Are you sure you want to delete this activity?");
    if (!confirm) return;

    try {
      const res = await fetch(`${BASE_URL}/trip/${tripId}/itineraries/${activityId}`, {
        method: "DELETE",
      });

      if (res.ok) {
        setActivities((prev) => prev.filter((a) => a.itineraryId !== activityId));
        if (triggerCalendarRefresh) triggerCalendarRefresh(); // refresh calendar
      } else {
        console.error("Failed to delete itinerary");
      }
    } catch (err) {
      console.error("Error deleting itinerary:", err);
    }
  };

  return (
    <div className="border rounded p-3">
      <div className="d-flex justify-content-between align-items-center mb-2">
        <strong>List of activities</strong>
        <button
          className="btn btn-link p-0 text-decoration-none"
          data-bs-toggle="modal"
          data-bs-target="#addActivityModal"
        >
          + Add Activity
        </button>
      </div>

      <div className="list-group">
        {activities.map((activity) => (
          <div
            key={activity.itineraryId}
            className="list-group-item d-flex justify-content-between align-items-center py-2 px-3"
          >
            <div>
              {activity.name} - {activity.date}
            </div>
            <button
              className="btn btn-sm btn-danger"
              onClick={() => handleDelete(activity.itineraryId)}
            >
              Delete
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}
