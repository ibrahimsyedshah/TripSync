import React, { useEffect, useState } from "react";
import { useLocation } from "react-router-dom";
import { Modal } from "bootstrap";
import TripDashboard from "../components/TripDashboard";
import Itineraries from "../components/Itineraries";
import Expenses from "../components/Expenses";
import TextInput from "../components/TextInput";
const BASE_URL = "http://localhost:8081/api/";

export default function Trip() {
  const location = useLocation();
  const trip = location.state?.trip;
  const [tripMembers, setTripMembers] = useState([]);
  const [activities, setActivities] = useState([]);
  const [newActivity, setNewActivity] = useState({ name: "", date: "" });

  const [expenses, setExpenses] = useState([]);
  const [newExpense, setNewExpense] = useState({name: "", amount: "", isPaid: false});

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
          setExpenses(expensesData);
        }
      } catch (err) {
        console.error(err);
      }
    };

    fetchTripData();
  }, [trip]);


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
      isPaid: newExpense.isPaid
    };

    try {
      const res = await fetch(`${BASE_URL}trip/${trip.tripId}/expenses`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(expense),
      });

      if (res.ok) {
        const savedExpense = await res.json();
        setExpenses([...expenses, savedExpense]);
        setNewExpense({ name: "", amount: "", isPaid: false });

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
                      id="dashboard-tab"
                      data-bs-toggle="pill"
                      data-bs-target="#dashboard"
                      type="button"
                      role="tab"
                    >
                      Dashboard
                    </button>
                  </li>
                  <li className="nav-item" role="presentation">
                    <button
                      className="nav-link w-100 text-dark rounded-0"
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
                      id="dashboard"
                      role="tabpanel"
                      aria-labelledby="dashboard-tab"
                  >
                    <h1>Trip Overview</h1>
                    <TripDashboard
                      trip={trip}
                      tripMembers={tripMembers}
                      activities={activities}
                      totalExpenses={expenses ? expenses.reduce((sum, e) => sum + Number(e.amount), 0) : 0}
                    />
                  </div>
                  <div
                    className="tab-pane fade"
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
                    <Expenses expenses={expenses} />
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
                  <button type="submit" className="btn btn-primary" data-bs-dismiss="modal">Add Itinerary</button>
                  <button type="button" className="btn btn-secondary" data-bs-dismiss="modal"> Cancel</button>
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
                  <div className="mb-3">
                    <TextInput
                        type="text"
                        label="Expense Name"
                        value={newExpense.name ?? ""}
                        placeholder="Enter name"
                        onChange={setField(setNewExpense)("name")} />
                  </div>

                  <div className="mb-3">
                    <TextInput
                        type="number"
                        label="Expense Amount"
                        value={newExpense.amount ?? ""}
                        placeholder="Enter amount"
                        onChange={setField(setNewExpense)("amount")}
                    />
                  </div>

                  <div className="form-check mb-3">
                    <input
                        className="form-check-input"
                        type="checkbox"
                        id="paidCheckbox"
                        checked={newExpense.isPaid}
                        onChange={(e) => setField(setNewExpense)("isPaid")(e.target.checked)}
                    />
                    <label className="form-check-label" htmlFor="paidCheckbox">
                      Paid
                    </label>
                  </div>

                </div>
                <div className="modal-footer">
                  <button type="submit" className="btn btn-primary" data-bs-dismiss="modal">Add Expense</button>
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