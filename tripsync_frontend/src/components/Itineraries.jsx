import React, { useState } from "react";

export default function Itineraries({activities}) {

    return (
        <div className="border rounded p-3">
            <div className="d-flex justify-content-between align-items-center mb-2">
                <strong>List of activities</strong>
                <button className="btn btn-link p-0 text-decoration-none" data-bs-toggle="modal" data-bs-target="#addActivityModal">
                + Add Activity
                </button>
            </div>

            <div className="list-group">
                {activities.map((activity, index) => (
                <div
                    key={index}
                    className="list-group-item py-2 px-3"
                >
                    {activity.activity} - {activity.date}
                </div>
                ))}
            </div>
        </div>
    )
}