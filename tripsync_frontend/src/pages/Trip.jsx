import React, { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { Modal } from "bootstrap";
import { useAuth } from "../AuthContext";
import TripDashboard from "../components/TripDashboard";
import Itineraries from "../components/Itineraries";
import Expenses from "../components/Expenses";
import TextInput from "../components/TextInput";
import "../styles/Trip.css";
import "../styles/buttonStyles.css";
import Calendar from "./Calendar";

import Comment from "../components/Comment";
const BASE_URL = "http://localhost:8081/api/";

export default function Trip() {
  const location = useLocation();
  const { user } = useAuth();
  const trip = location.state?.trip;

    // Force reload on first mount to ensure calendar renders correctly
  useEffect(() => {
    const reloaded = sessionStorage.getItem("tripReloaded");
    if (!reloaded) {
      sessionStorage.setItem("tripReloaded", "true");
      window.location.reload();
    } else {
      // clear flag so next trip change can trigger again
      sessionStorage.removeItem("tripReloaded");
    }
  }, []);

  const navigate = useNavigate();
  const [tripMembers, setTripMembers] = useState([]);
  const [activities, setActivities] = useState([]);
  const [newActivity, setNewActivity] = useState({ name: "", date: "" });
  //calendar refresh trigger
  const [calendarRefreshTrigger, setCalendarRefreshTrigger] = useState(0);

  const [expenses, setExpenses] = useState([]);
  const [newExpense, setNewExpense] = useState({
    name: "",
    amount: "",
    paidByUserId: null,
    expenseSplits: tripMembers.map(m => ({userId: m.userId, amount : 0}))
  });

  // Fetch trip members and activities for current trip
  useEffect(() => {
    if (!trip) return;

    const fetchTripData = async () => {
      try {
        // Fetch members
        const membersResponse = await fetch(`${BASE_URL}trip/${trip.tripId}/members`);
        if (membersResponse.ok) {
          const membersData = await membersResponse.json();
          setTripMembers(membersData);
          console.log("Trip members fetched:", membersData);
        }

        // Fetch activities
        const activitiesResponse = await fetch(`${BASE_URL}trip/${trip.tripId}/itineraries`);
        if (activitiesResponse.ok) {
          const activitiesData = await activitiesResponse.json();
          setActivities(activitiesData);
        }

        // Fetch expenses
        const expensesResponse = await fetch(`${BASE_URL}trip/${trip.tripId}/expenses`);
        if (expensesResponse.ok) {
          const expensesData = await expensesResponse.json();
          console.log("Fetched expenses:", expensesData);
          setExpenses(expensesData);
        }
      } catch (err) {
        console.error(err);
      }
    };

    fetchTripData();
  }, [trip]);

  useEffect(() => {
    if (tripMembers.length > 0) {
      setNewExpense(prev => ({
        ...prev,
        paidByUserId: prev.paidByUserId || tripMembers[0].userId, // default to first member
        expenseSplits: tripMembers.map(m => ({ userId: m.userId, amount: 0 }))
      }));
    }
  }, [tripMembers]);

  const deleteTrip = async () => {
    if (!trip) return;
    var alertText = trip.role === "admin" ? "Are you sure you want to delete this trip? This action cannot be undone." : "Are you sure you want to leave this trip?"
    const confirmed = window.confirm(alertText);
    if (!confirmed) return;

    try {
      var apiUrl = trip.role === "admin" ? `${BASE_URL}trip/delete/${trip.tripId}` : `${BASE_URL}trip/${trip.tripId}/${user.userId}/delete/member`
      const res = await fetch(apiUrl, {
        method: "DELETE",
      });

      if (res.ok) {
        // navigate back to dashboard after deletion
        navigate("/dashboard");
      } else {
        const data = await res.json().catch(() => ({}));
        alert(data.message || "Failed to delete or leave trip");
      }
    } catch (err) {
      console.error(err);
      alert("Error connecting to server");
    }
  };


  const handleAddActivities = async (e) => {
    e.preventDefault();
    if (!trip) return;

    const itinerary = {
      name: newActivity.name,
      date: newActivity.date
    };

    try {
      const res = await fetch(`${BASE_URL}trip/${trip.tripId}/itineraries`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(itinerary),
      });

      if (res.ok) {
        const savedActivity = await res.json();
        setActivities([...activities, savedActivity]);
        setNewActivity({ name: "", date: "" });

        setCalendarRefreshTrigger(prev => prev + 1); // force calendar to refresh

        const el = document.getElementById("addActivityModal");
        const bsModal = Modal.getInstance(el) || new Modal(el);
        bsModal.hide();
      } else {
        alert("Failed to save activity");
      }
    } catch (err) {
      console.error(err);
      alert("Error connecting to server");
    }
  };

  const handleAddExpense = async (e) => {
    e.preventDefault();
    if (!trip) return;

    const expense = {
      name: newExpense.name,
      amount: parseFloat(newExpense.amount),
      paidByUserId: newExpense.paidByUserId,
      expenseSplits: newExpense.expenseSplits
    };
    console.log("Sending expense to backend:", expense);
    try {
      const res = await fetch(`${BASE_URL}trip/${trip.tripId}/expenses`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(expense),
      });

      if (res.ok) {
        const savedExpense = await res.json();
        setExpenses([...expenses, savedExpense]);
        setNewExpense({ name: "", amount: "", paidByUserId: null,
          expenseSplits: tripMembers.map(m => ({ userId: m.userId, amount: 0 }))});

        const el = document.getElementById("addExpenseModal");
        const bsModal = Modal.getInstance(el) || new Modal(el);
        bsModal.hide();
      } else {
        alert("Failed to save expense");
      }
    } catch (err) {
      console.error(err);
      alert("Error connecting to server");
    }
  };

  const setField = (stateSetter) => (key) => (val) => {
    stateSetter((prev) => ({ ...prev, [key]: val }));
  };

  return (
    <>

  <div className="trip-page page-surface">
        <aside className="left-sidebar" aria-label="Trip navigation">
          <div className="sidebar-header">
            <div className="brand">🌏</div>
            <div className="trip-name">{trip?.title}</div>
          </div>

          <ul className="nav flex-column nav-pills sidebar-nav" id="tripTabs" role="tablist">
            <li className="nav-item" role="presentation">
              <button
                className="nav-link active"
                id="dashboard-tab"
                data-bs-toggle="pill"
                data-bs-target="#dashboard"
                type="button"
                role="tab"
              >
                🗺️ Overview
              </button>
            </li>
            <li className="nav-item" role="presentation">
              <button
                className="nav-link"
                id="itinerary-tab"
                data-bs-toggle="pill"
                data-bs-target="#itinerary"
                type="button"
                role="tab"
              >
                📅 Itinerary
              </button>
            </li>
            <li className="nav-item" role="presentation">
              <button
                className="nav-link"
                id="expenses-tab"
                data-bs-toggle="pill"
                data-bs-target="#expenses"
                type="button"
                role="tab"
              >
                💸 Expenses
              </button>
            </li>
            <li className="nav-item" role="presentation">
              <button
                className="nav-link"
                id="calendar-tab"
                data-bs-toggle="pill"
                data-bs-target="#calendar"
                type="button"
                role="tab"
              >
                📆 Calendar
              </button>
            </li>
            <li className="nav-item mt-auto" role="presentation">
              <button
                className="nav-link"
                id="comments-tab"
                data-bs-toggle="pill"
                data-bs-target="#comments"
                type="button"
                role="tab"
              >
                💬 Comments
              </button>
            </li>
          </ul>
        </aside>

        <main className="trip-content">
          <header className="trip-header">
            <h1>🛳️ Organise {trip?.title || "your"} trip</h1>
          </header>

          <section className="tab-panel-wrapper">
            <div className="tab-content" id="tripTabsContent">
              <div
                className="tab-pane fade show active"
                id="dashboard"
                role="tabpanel"
                aria-labelledby="dashboard-tab"
              >
                <div style={{ position: 'relative', paddingBottom: 28 }}>
                  <TripDashboard
                    trip={trip}
                    tripMembers={tripMembers}
                    activities={activities}
                    totalExpenses={expenses ? expenses.reduce((sum, e) => sum + Number(e.amount), 0) : 0}
                  />

                  <div style={{ position: 'absolute', right: 0, bottom: 0 }}>
                    <button className="btn btn-danger" onClick={deleteTrip}>{trip.role === "admin" ? "Delete trip": "Leave trip"}</button>
                  </div>
                </div>
              </div>
              <div
                className="tab-pane fade"
                id="itinerary"
                role="tabpanel"
                aria-labelledby="itinerary-tab"
              >
                <Itineraries
                  activities={activities}
                  tripId={trip?.tripId}
                  setActivities={setActivities}
                  triggerCalendarRefresh={() => setCalendarRefreshTrigger(prev => prev + 1)}
                />
              </div>
              <div
                className="tab-pane fade"
                id="expenses"
                role="tabpanel"
                aria-labelledby="expenses-tab"
              >
                <Expenses
                    expenses={expenses}
                    tripId={trip?.tripId}
                    setExpenses={setExpenses}
                    tripMembers={tripMembers}
                />
              </div>
              <div
                className="tab-pane fade"
                id="calendar"
                role="tabpanel"
                aria-labelledby="calendar-tab"
              >
                <Calendar tripId={trip?.tripId} refreshTrigger={calendarRefreshTrigger} />
              </div>
              <div
                className="tab-pane fade"
                id="comments"
                role="tabpanel"
                aria-labelledby="comments-tab"
              >
                <Comment trip={trip}/>
              </div>
            </div>
          </section>
        </main>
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
                      value={newActivity.name ?? ""}
                      placeholder="Enter activity"
                      onChange={setField(setNewActivity)("name")} />
                  </div>

                  <div className="mb-3">
                    <TextInput
                      type="datetime-local"
                      label="Activity Date & Time"
                      value={newActivity.date ?? ""}
                      onChange={setField(setNewActivity)("date")} />
                  </div>

                </div>
                <div className="modal-footer">
                  <button type="submit" className="btn-primary" data-bs-dismiss="modal">Add Itinerary</button>
                  <button type="button" className="btn-secondary" data-bs-dismiss="modal"> Cancel</button>
                </div>
              </form>
            </div>
          </div>
        </div>

        {/* Add Expense Modal */}
      <div
          className="modal fade"
          id="addExpenseModal"
          tabIndex="-1"
          aria-hidden="true"
      >
        <div className="modal-dialog">
          <div className="modal-content">
            <form onSubmit={handleAddExpense}>
              <div className="modal-header">
                <h5 className="modal-title">Add New Expense</h5>
                <button
                    type="button"
                    className="btn-close"
                    data-bs-dismiss="modal"
                    aria-label="Close"
                ></button>
              </div>

              <div className="modal-body">
                {/* Expense Name */}
                <div className="mb-3">
                  <TextInput
                      type="text"
                      label="Expense Name"
                      value={newExpense.name ?? ""}
                      placeholder="Enter name"
                      onChange={setField(setNewExpense)("name")}
                  />
                </div>

                {/* Expense Amount */}
                <div className="mb-3">
                  <TextInput
                      type="number"
                      label="Expense Amount"
                      value={newExpense.amount ?? ""}
                      placeholder="Enter amount"
                      onChange={setField(setNewExpense)("amount")}
                  />
                </div>

                {/* Paid By Selector */}
                <div className="mb-3">
                  <label className="form-label">Paid By</label>
                  <select
                      className="form-select"
                      value={newExpense.paidByUserId ?? ""}
                      onChange={(e) =>
                          setNewExpense(prev => ({ ...prev, paidByUserId: parseInt(e.target.value) }))
                      }
                      disabled={tripMembers.length === 0}
                  >
                    <option value="">Select a member</option>
                    {tripMembers.map(member => (
                        <option key={member.userId} value={member.userId}>
                          {member.username}
                        </option>
                    ))}
                  </select>
                </div>

                {/* Expense Splits */}
                <div className="mb-3">
                  <label className="form-label">Expense Splits</label>
                  {tripMembers.map((member, index) => (
                      <div key={member.userId} className="d-flex align-items-center mb-1">
                        <span className="me-2">{member.username}:</span>
                        <input
                            type="number"
                            min="0"
                            className="form-control"
                            style={{ width: "100px" }}
                            value={newExpense.expenseSplits?.[index]?.amount || 0}
                            onChange={(e) => {
                              const value = parseFloat(e.target.value) || 0;
                              setNewExpense(prev => {
                                const updatedSplits = prev.expenseSplits ? [...prev.expenseSplits] : [];
                                updatedSplits[index] = { ...updatedSplits[index], userId: member.userId, amount: value };
                                return { ...prev, expenseSplits: updatedSplits };
                              });
                            }}
                        />
                      </div>
                  ))}
                </div>
              </div>

              <div className="modal-footer">
                <button type="submit" className="btn-primary" data-bs-dismiss="modal">
                  Add Expense
                </button>
                <button type="button" className="btn-secondary" data-bs-dismiss="modal">
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>

    </>
  )
}