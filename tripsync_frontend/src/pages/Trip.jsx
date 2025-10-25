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

  // Trip members
  const [tripMembers, setTripMembers] = useState([]);

  // Active trip members
  const [activeTripMembers, setActiveTripMembers] = useState([]);

  // Activities
  const [activities, setActivities] = useState([]);

  // New activity form state
  const [newActivity, setNewActivity] = useState({ name: "", date: "" });
  
  //calendar refresh trigger
  const [calendarRefreshTrigger, setCalendarRefreshTrigger] = useState(0);
  const [sidebarOpen, setSidebarOpen] = useState(false);
  // Expenses state
  const [expenses, setExpenses] = useState([]);
  // editing state: when non-null we are editing that expense id
  const [editingExpenseId, setEditingExpenseId] = useState(null);
  
  const [newExpense, setNewExpense] = useState({
    name: "",
    amount: "",
    paidByUserId: "",
    // "custom" = manual per-member inputs, "equally" = computed equal split across included members
    splitMode: "custom",
    expenseSplits: activeTripMembers.map(m => ({ userId: m.userId, amount: 0, included: true }))
  });

  // Expense validation state
  const [expenseErrors, setExpenseErrors] = useState({
    name: "",
    amount: "",
    paidBy: "",
    splits: [],
    splitsSum: ""
  });
  const [isExpenseValid, setIsExpenseValid] = useState(false);

  // Validate expense form whenever inputs change
  useEffect(() => {
    const errs = { name: "", amount: "", paidBy: "", splits: [], splitsSum: "" };
    const name = (newExpense.name ?? "").toString().trim();
    const amount = parseFloat(newExpense.amount);
    const paid = newExpense.paidByUserId;
    const splits = Array.isArray(newExpense.expenseSplits) ? newExpense.expenseSplits : [];

    if (!name) errs.name = "Expense name cannot be empty";
    if (isNaN(amount) || amount <= 0) errs.amount = "Enter a positive amount";
    if (paid === "" || paid == null || Number.isNaN(Number(paid))) errs.paidBy = "Select who paid the expense";

    // per-split checks only for included members
    for (let i = 0; i < (activeTripMembers.length || 0); i++) {
      const member = activeTripMembers[i];
      const split = splits.find(s => s.userId === member.userId) || { amount: 0, included: true };
      if (!split.included) {
        errs.splits[i] = "";
        continue;
      }
      const sAmount = parseFloat(split?.amount);
      if (isNaN(sAmount) || sAmount < 0) {
        errs.splits[i] = "Enter a number ≥ 0";
      } else {
        errs.splits[i] = "";
      }
    }

    // sum check only when amount is a valid number
    if (!isNaN(amount)) {
      const sum = splits.reduce((acc, s) => acc + ((s.included ? parseFloat(s?.amount || 0) : 0)), 0);
      if (Math.abs(sum - amount) > 0.01) errs.splitsSum = "Splits must sum to the total amount";
    }

    setExpenseErrors(errs);
    // determine overall validity (no non-empty error strings)
    const hasError =
      errs.name || errs.amount || errs.paidBy || errs.splits.some((s) => s) || errs.splitsSum;
    setIsExpenseValid(!hasError);
  }, [newExpense, tripMembers, activeTripMembers]);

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

        // Fetch active members
        const activeMembersResponse = await fetch(`${BASE_URL}trip/${trip.tripId}/members/active`);
        if (activeMembersResponse.ok) {
          const activeMembersData = await activeMembersResponse.json();
          setActiveTripMembers(activeMembersData);
          console.log("Active trip members fetched:", activeMembersData);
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

  // Helper to compute equal splits
  const computeEqualSplits = (amount, splits) => {
    const totalCents = Math.round((Number(amount) || 0) * 100);
    const included = (splits || []).filter(s => s.included);
    const count = included.length;
    if (count === 0) {
      return (splits || []).map(s => ({ ...s, amount: 0 }));
    }
    const base = Math.floor(totalCents / count);
    let remainder = totalCents - base * count;
    return (splits || []).map(s => {
      if (!s.included) return { ...s, amount: 0 };
      const cents = base + (remainder > 0 ? 1 : 0);
      if (remainder > 0) remainder--;
      return { ...s, amount: cents / 100 };
    });
  };

  // When amount, splitMode or tripMembers change and mode is "equally",
  // recompute the per-member split amounts automatically.
  useEffect(() => {
    if (newExpense.splitMode !== "equally") return;
    setNewExpense(prev => {
      const prevSplits = Array.isArray(prev.expenseSplits) ? prev.expenseSplits : [];
      const aligned = activeTripMembers.map(m => {
        const found = prevSplits.find(s => Number(s.userId) === Number(m.userId));
        return { userId: m.userId, amount: found ? found.amount : 0, included: found ? !!found.included : true };
      });
      const updatedSplits = computeEqualSplits(prev.amount, aligned);
      // avoid setting state if nothing changed (prevents loop)
      const same = aligned.length === updatedSplits.length &&
        aligned.every((a, i) => Number(a.amount || 0) === Number(updatedSplits[i].amount || 0) && a.included === updatedSplits[i].included);
      if (same) return prev;
      return { ...prev, expenseSplits: updatedSplits };
    });
  }, [newExpense.amount, newExpense.splitMode, tripMembers, activeTripMembers]);

  // When tripMembers change, ensure newExpense.expenseSplits is aligned with members
  useEffect(() => {
    if (activeTripMembers.length > 0) {
      setNewExpense(prev => {
        const prevSplits = Array.isArray(prev.expenseSplits) ? prev.expenseSplits : [];
        const newSplits = activeTripMembers.map(m => {
          const found = prevSplits.find(s => s.userId === m.userId);
          return { userId: m.userId, amount: found ? found.amount : 0, included: found ? (typeof found.included === "boolean" ? found.included : true) : true };
        });
        return {
          ...prev,
          paidByUserId: prev.paidByUserId ?? "",
          expenseSplits: newSplits
        };
      });
    }
  }, [activeTripMembers]);

  // Delete trip or leave as member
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

  // Handle adding new activity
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

  useEffect(() => {
    const modalEl = document.getElementById("addExpenseModal");
    if (!modalEl) return;

    const handleHidden = () => {
      // Remove any lingering backdrops
      document.querySelectorAll('.modal-backdrop').forEach(el => el.remove());
      document.body.classList.remove('modal-open');
      document.body.style.removeProperty('overflow');
      document.body.style.removeProperty('padding-right');

      // Reset form to ensure it's clean for next open
      setNewExpense({
        name: "",
        amount: "",
        paidByUserId: "",
        splitMode: "custom",
        expenseSplits: activeTripMembers.map(m => ({ userId: m.userId, amount: 0, included: true }))
      });
      setEditingExpenseId(null);
    };

    modalEl.addEventListener('hidden.bs.modal', handleHidden);

    return () => {
      modalEl.removeEventListener('hidden.bs.modal', handleHidden);
    };
  }, [activeTripMembers]);

  // Handle adding new expense
  const handleAddExpense = async (e) => {
    e.preventDefault();
    if (!trip) return;

    if (!isExpenseValid) {
      return;
    }

    const expense = {
      name: (newExpense.name ?? "").toString().trim(),
      amount: parseFloat(newExpense.amount),
      paidByUserId: newExpense.paidByUserId === "" ? null : Number(newExpense.paidByUserId),
      expenseSplits: (newExpense.expenseSplits || []).map(s => ({ userId: s.userId, amount: Number(s.amount) || 0, included: !!s.included }))
    };

    try {
      const method = editingExpenseId ? "PUT" : "POST";
      const url = editingExpenseId
          ? `${BASE_URL}trip/${trip.tripId}/expenses/${editingExpenseId}`
          : `${BASE_URL}trip/${trip.tripId}/expenses`;

      const res = await fetch(url, {
        method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(expense),
      });

      if (!res.ok) {
        const text = await res.text().catch(() => null);
        console.error("Add/update expense failed:", res.status, text);
        console.debug("Expense payload sent:", expense);
        alert(text || `Failed to save expense (status ${res.status})`);
        return;
      }

      const savedExpenseRaw = await res.json();
      const savedExpense = {
        ...savedExpenseRaw,
        expenseSplits: (savedExpenseRaw.expenseSplits || []).map(s => ({ userId: Number(s.userId), amount: Number(s.amount) || 0, included: !!s.included }))
      };

      if (editingExpenseId) {
        setExpenses(prev => prev.map(ex => (Number(ex.expenseId) === Number(editingExpenseId) ? savedExpense : ex)));
      } else {
        setExpenses(prev => [...prev, savedExpense]);
      }

      setNewExpense({
        name: "",
        amount: "",
        paidByUserId: "",
        splitMode: "custom",
        expenseSplits: activeTripMembers.map(m => ({ userId: m.userId, amount: 0, included: true }))
      });
      setEditingExpenseId(null);

      const modalEl = document.getElementById("addExpenseModal");
      if (modalEl) {
        const bsModal = Modal.getInstance(modalEl);
        if (bsModal) {
          bsModal.hide();
        }
      }

    } catch (err) {
      console.error(err);
      alert("Error connecting to server");
    }
  };

  const setField = (stateSetter) => (key) => (val) => {
    stateSetter((prev) => ({ ...prev, [key]: val }));
  };

  // Called by Expenses component to open the modal pre-filled for editing
  const openEditExpense = (expense) => {
    // normalize incoming expense to our form shape
    const splits = (expense.expenseSplits || []).map(s => ({ userId: Number(s.userId), amount: Number(s.amount) || 0, included: !!s.included }));
    // if server used different id key names, try both
    setNewExpense({
      name: expense.name ?? "",
      amount: expense.amount ?? "",
      paidByUserId: expense.paidByUserId ?? expense.paidBy ?? "",
      splitMode: "custom",
      expenseSplits: activeTripMembers.map(m => {
        const found = splits.find(s => Number(s.userId) === Number(m.userId));
        return found ? found : { userId: m.userId, amount: 0, included: true };
      })
    });
    setEditingExpenseId(expense.expenseId ?? expense.id ?? null);

    // show modal programmatically
    const el = document.getElementById("addExpenseModal");
    if (el) {
      let bsModal = Modal.getInstance(el);
      if (!bsModal) {
        bsModal = new Modal(el, { backdrop: 'static', keyboard: false });
      }
      bsModal.show();
    }

  };

  return (
    <>

  <div className="trip-page page-surface">
    <aside className={`left-sidebar ${sidebarOpen ? 'open' : ''}`} aria-label="Trip navigation">
          <div className="sidebar-header blur-when-sidebar">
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
                onClick={() => setSidebarOpen(false)}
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
                onClick={() => setSidebarOpen(false)}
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
                onClick={() => setSidebarOpen(false)}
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
                onClick={() => setSidebarOpen(false)}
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
                onClick={() => setSidebarOpen(false)}
              >
                💬 Comments
              </button>
            </li>
          </ul>
        </aside>

        {/* mobile backdrop for off-canvas sidebar */}
        <div className={`sidebar-backdrop ${sidebarOpen ? 'visible' : ''}`} onClick={() => setSidebarOpen(false)} />
 
        <main className="trip-content">
          <header className="trip-header blur-when-nav">
            <div className="trip-header-row ">
              <button className="mobile-sidebar-toggle" onClick={() => setSidebarOpen((v) => !v)} aria-label="Open navigation">
                <span></span>
              </button>
              <h1>🛳️ Organise {trip?.title || "your"} trip</h1>
            </div>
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
                    tripMembers={activeTripMembers}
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
                    onEditExpense={openEditExpense}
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
                <h5 className="modal-title">{editingExpenseId ? "Edit Expense" : "Add New Expense"}</h5>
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
                 {expenseErrors.name && (
                   <div className="text-danger small mt-1">{expenseErrors.name}</div>
                 )}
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
                 {expenseErrors.amount && (
                   <div className="text-danger small mt-1">{expenseErrors.amount}</div>
                 )}
                </div>

                {/* Paid By Selector */}
                <div className="mb-3">
                  <label className="form-label">Paid By</label>
                  <select
                      className="form-select"
                      value={newExpense.paidByUserId ?? ""}
                      onChange={(e) =>
                          setNewExpense(prev => ({ ...prev, paidByUserId: e.target.value === "" ? "" : parseInt(e.target.value) }))
                      }
                      disabled={activeTripMembers.length === 0}
                  >
                    <option value="">Select a member</option>
                    {activeTripMembers.map(member => (
                        <option key={member.userId} value={member.userId}>
                          {member.username}
                        </option>
                    ))}
                  </select>
                 {expenseErrors.paidBy && (
                   <div className="text-danger small mt-1">{expenseErrors.paidBy}</div>
                 )}
                </div>

                {/* Split mode selector */}
                <div className="mb-3">
                  <label className="form-label">Split mode</label>
                  <select
                    className="form-select"
                    value={newExpense.splitMode ?? "custom"}
                    onChange={(e) => {
                      const mode = e.target.value;
                      setNewExpense(prev => {
                        const prevSplits = Array.isArray(prev.expenseSplits) ? prev.expenseSplits : [];
                        // if switching to equally, compute amounts immediately
                        if (mode === "equally") {
                          const aligned = activeTripMembers.map(m => {
                            const found = prevSplits.find(s => Number(s.userId) === Number(m.userId));
                            return { userId: m.userId, amount: found ? found.amount : 0, included: found ? !!found.included : true };
                          });
                          return { ...prev, splitMode: mode, expenseSplits: computeEqualSplits(prev.amount, aligned) };
                        }
                        // switching to custom: keep current computed amounts but allow edits
                        return { ...prev, splitMode: mode };
                      });
                    }}
                  >
                    <option value="equally">Equally</option>
                    <option value="custom">Custom</option>
                  </select>
                </div>

                {/* Expense Splits */}
                <div className="mb-3">
                  <label className="form-label">Expense Splits</label>
                  {activeTripMembers.map((member, index) => {
                    const split = (newExpense.expenseSplits || []).find(s => Number(s.userId) === Number(member.userId)) || { amount: 0, included: true };
                    return (
                      <div key={member.userId} className="d-flex align-items-center mb-1">
                        <input
                          type="checkbox"
                          className="form-check-input me-2"
                          id={`split-included-${member.userId}`}
                          checked={!!split.included}
                          onChange={(e) => {
                            const included = e.target.checked;
                            setNewExpense(prev => {
                              const updated = Array.isArray(prev.expenseSplits) ? [...prev.expenseSplits] : [];
                              const i = updated.findIndex(s => Number(s.userId) === Number(member.userId));
                              if (i >= 0) {
                                updated[i] = { ...updated[i], included };
                              } else {
                                updated.push({ userId: member.userId, amount: 0, included });
                              }
                              // if in equally mode, recompute amounts after toggling inclusion
                              if (prev.splitMode === "equally") {
                                const aligned = activeTripMembers.map(m => {
                                  const f = updated.find(s => Number(s.userId) === Number(m.userId));
                                  return { userId: m.userId, amount: f ? f.amount : 0, included: f ? !!f.included : true };
                                });
                                return { ...prev, expenseSplits: computeEqualSplits(prev.amount, aligned) };
                              }
                              return { ...prev, expenseSplits: updated };
                            });
                          }}
                        />
                        <label htmlFor={`split-included-${member.userId}`} className="me-2" style={{ minWidth: 120 }}>{member.username}:</label>

                        {newExpense.splitMode === "equally" ? (
                          // show computed, non-editable amount
                          <div style={{ width: 100 }}>
                            <input
                              type="text"
                              readOnly
                              className="form-control-plaintext"
                              value={Number(split.amount || 0).toFixed(2)}
                              aria-label={`${member.username} share`}
                            />
                            {expenseErrors.splits?.[index] && (
                              <div className="text-danger small ms-2">{expenseErrors.splits[index]}</div>
                            )}
                          </div>
                        ) : (
                          // custom mode: editable inputs as before
                          <>
                            {split.included ? (
                              <>
                                <input
                                  type="number"
                                  min="0"
                                  className="form-control"
                                  style={{ width: "100px" }}
                                  value={split.amount ?? 0}
                                  onChange={(e) => {
                                    const raw = e.target.value;
                                    const value = raw === "" ? "" : parseFloat(raw) || 0;
                                    setNewExpense(prev => {
                                      const updated = Array.isArray(prev.expenseSplits) ? [...prev.expenseSplits] : [];
                                      const i = updated.findIndex(s => Number(s.userId) === Number(member.userId));
                                      if (i >= 0) {
                                        updated[i] = { ...updated[i], amount: value, included: true };
                                      } else {
                                        updated.push({ userId: member.userId, amount: value, included: true });
                                      }
                                      return { ...prev, expenseSplits: updated };
                                    });
                                  }}
                                />
                                {expenseErrors.splits?.[index] && (
                                  <div className="text-danger small ms-2">{expenseErrors.splits[index]}</div>
                                )}
                              </>
                            ) : (
                              <div className="text-muted small ms-2">excluded</div>
                            )}
                          </>
                        )}
                      </div>
                    );
                  })}
                  {expenseErrors.splitsSum && (
                    <div className="text-danger small mt-1">{expenseErrors.splitsSum}</div>
                  )}
                </div>
              </div>

              <div className="modal-footer">
                 <button
                   type="submit"
                   className="btn-primary"
                   data-bs-dismiss="modal"
                   disabled={!isExpenseValid}
                 >
                  {editingExpenseId ? "Save changes" : "Add Expense"}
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