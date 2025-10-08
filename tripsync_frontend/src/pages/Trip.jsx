import React, { useState } from "react";
import { useLocation } from "react-router-dom";
import { Modal } from "bootstrap";
import Itineraries from "../components/Itineraries";
import TextInput from "../components/TextInput";

export default function Trip() {
  const location = useLocation();
  const trip = location.state?.trip;
  const [activities, setActivities] = useState([]);
  const [newActivity, setNewActivity] = useState({ activity: "", date: "" });

  const handleAddActivities = async (e) => {
    e.preventDefault();

    const itinerary = {
      activity: newActivity.activity,
      date: newActivity.date
    };

    setActivities([...activities, itinerary]);
    setNewActivity({ activity: "", date: "" });

    // close modal
    const el = document.getElementById("addActivityModal");
    const bsModal = Modal.getInstance(el) || new Modal(el);
    bsModal.hide();
  };

  const setField = (key) => (val) => {
    setNewActivity((prev) => ({ ...prev, [key]: val }));
  };

  return (
    <>

      <style>{
        `.nav-pills .nav-link.active {
            background-color: #e0e0e0 !important;
            color: black !important;
          }`}
      </style>

      <div className="container" style={{ marginTop: "130px" }}>
        <h1 className="text-center">🛳️ Organise {trip.title} trip</h1>
        <div className="row justify-content-center mt-5">
          {/* Responsive max width wrapper */}
          <div className="col-12 col-md-10 col-lg-9 col-xl-8">
            <div className="row g-4" style={{ height: "430px" }}>
              {/* Sidebar (full width on mobile, column on md+) */}
              <div className="col-12 col-md-2 p-0" style={{ backgroundColor: "#f5f5f5" }}>
                <h5 className="mb-3 pt-3 ps-2">Trip Planner</h5>
                <ul
                  className="nav nav-pills flex-md-column gap-2"
                  id="tripTabs"
                  role="tablist"
                >
                  <li className="nav-item" role="presentation">
                    <button
                      className="nav-link w-100 active text-dark rounded-0"
                      id="itinerary-tab"
                      data-bs-toggle="pill"
                      data-bs-target="#itinerary"
                      type="button"
                      role="tab"
                    >
                      Itinerary
                    </button>
                  </li>
                  <li className="nav-item" role="presentation">
                    <button
                      className="nav-link w-100 text-dark rounded-0"
                      id="expenses-tab"
                      data-bs-toggle="pill"
                      data-bs-target="#expenses"
                      type="button"
                      role="tab"
                    >
                      Expenses
                    </button>
                  </li>
                  <li className="nav-item" role="presentation">
                    <button
                      className="nav-link w-100 text-dark rounded-0"
                      id="expenses-tab"
                      data-bs-toggle="pill"
                      data-bs-target="#calendar"
                      type="button"
                      role="tab"
                    >
                      Calendar
                    </button>
                  </li>
                  <li className="nav-item" role="presentation">
                    <button
                      className="nav-link w-100 text-dark rounded-0"
                      id="expenses-tab"
                      data-bs-toggle="pill"
                      data-bs-target="#comments"
                      type="button"
                      role="tab"
                    >
                      Comment
                    </button>
                  </li>
                </ul>
              </div>

              {/* Tab content (full width on mobile, right pane on md+) */}
              <div className="col-12 col-md-8">
                <div className="tab-content" id="tripTabsContent">
                  <div
                    className="tab-pane fade show active"
                    id="itinerary"
                    role="tabpanel"
                    aria-labelledby="itinerary-tab"
                  >
                    <h1>Itinerary</h1>
                    <Itineraries activities={activities} />
                  </div>
                  <div
                    className="tab-pane fade"
                    id="expenses"
                    role="tabpanel"
                    aria-labelledby="expenses-tab"
                  >
                    <h1>Expenses</h1>
                  </div>
                  <div
                    className="tab-pane fade"
                    id="calendar"
                    role="tabpanel"
                    aria-labelledby="calendar-tab"
                  >
                    <h1>Calendar</h1>
                  </div>
                  <div
                    className="tab-pane fade"
                    id="comments"
                    role="tabpanel"
                    aria-labelledby="comments-tab"
                  >
                    <h1>Comments</h1>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Add Itinerary Modal */}
        <div
          className="modal fade"
          id="addActivityModal"
          tabIndex="-1"
          aria-hidden="true"
        >
          <div className="modal-dialog">
            <div className="modal-content">
              <form onSubmit={handleAddActivities}>
                <div className="modal-header">
                  <h5 className="modal-title">Add New Itinerary</h5>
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
                      label="Trip activity"
                      value={newActivity.activity ?? ""}
                      placeholder="Enter activity"
                      onChange={setField("activity")} />
                  </div>

                  <div className="mb-3">
                    <TextInput
                      type="date"
                      label="Activity Date"
                      value={newActivity.date ?? ""}
                      onChange={setField("date")} />
                  </div>

                </div>
                <div className="modal-footer">
                  <button type="submit" className="btn btn-primary" data-bs-dismiss="modal">Add Itinerary</button>
                  <button type="button" className="btn btn-secondary" data-bs-dismiss="modal"> Cancel</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>
    </>
  )
}