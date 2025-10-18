import React from "react";
import "../styles/elevations.css";
import ModalInvite from "./ModalInvite";
import { Modal } from "bootstrap";
const BASE_URL = "http://localhost:8081/api/trip/"

export default function TripDashboard({ trip, tripMembers, activities, totalExpenses }) {
    
    const handleSendInvites = async (emailList) => {
        console.log(emailList)
        try {
            const response = await fetch(`${BASE_URL}${trip?.tripId}/add/members`, {
                method: 'POST', 
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ emails : emailList })})

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
          
            const modalEl = document.getElementById("inviteModal");
            const modal = Modal.getInstance(modalEl) || new Modal(modalEl);
            modalEl.addEventListener('hidden.bs.modal', function () {
                alert('Members added successfully ✅');
            }, { once: true });
            modal.hide();
        }
        catch (error) {
          console.error(error)
        } 
    };

    return (
        <div>
            <div className="card mb-4 elev-1 position-relative">
                <button
                    className="btn btn-primary position-absolute"
                    style={{ top: "10px", right: "10px" }}
                    data-bs-toggle="modal"
                    data-bs-target="#inviteModal">
                    Add members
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

            <ModalInvite onSubmit={handleSendInvites}/>
        </div>
    );
}