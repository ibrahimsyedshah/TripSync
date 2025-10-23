import React, { useState, useEffect } from "react";
import { Pencil, Trash } from "lucide-react";

// helper to capitalise first letter
const capitalize = (s) => (typeof s === "string" && s.length > 0) ? s.charAt(0).toUpperCase() + s.slice(1) : s;

const BASE_URL = "http://localhost:8081/api";

export default function Expenses({ expenses, tripId, setExpenses, tripMembers, onEditExpense }) {
  const [expandedExpenseId, setExpandedExpenseId] = useState(null);
  const [openMenuId, setOpenMenuId] = useState(null); // which options menu is open

  useEffect(() => {
    // close any open menu when clicking outside
    const handleDocClick = () => setOpenMenuId(null);
    document.addEventListener("click", handleDocClick);
    return () => document.removeEventListener("click", handleDocClick);
  }, []);

  const handleDelete = async (expenseId) => {
    const confirmDel = window.confirm("Are you sure you want to delete this expense?");
    if (!confirmDel) return;
    try {
      const res = await fetch(`${BASE_URL}/trip/${tripId}/expenses/${expenseId}`, {
        method: "DELETE",
      });

      if (res.ok) {
        setExpenses((prev) => prev.filter((a) => a.expenseId !== expenseId));
      } else {
        const text = await res.text().catch(() => null);
        console.error("Failed to delete expense:", res.status, text);
        alert(text || `Failed to delete expense (status ${res.status})`);
      }
    } catch (err) {
      console.error("Error deleting expense:", err);
      alert("Error connecting to server");
    } finally {
      setOpenMenuId(null);
    }
  };

  const toggleExpand = (id) => {
    setExpandedExpenseId((prev) => (prev === id ? null : id));
  };

  // layout constants to keep alignment consistent
  const RIGHT_AMOUNT_MIN_WIDTH = 90;

  return (
    <div className="border rounded p-3">
      <div className="d-flex justify-content-between align-items-center mb-2">
        <strong>List of expenses</strong>
        <button className="btn btn-link p-0 text-decoration-none" data-bs-toggle="modal" data-bs-target="#addExpenseModal">
          + Add Expense
        </button>
      </div>

      <div className="list-group">
        {expenses.map((expense) => {
          const payer = (tripMembers || []).find(m => Number(m.userId) === Number(expense.paidByUserId));
          const isExpanded = expandedExpenseId === expense.expenseId;
          const isMenuOpen = openMenuId === expense.expenseId;

          return (
            <div key={expense.expenseId} className="mb-2 border rounded">
              <div
                className="list-group-item d-flex justify-content-between align-items-start py-2 px-3"
                style={{ cursor: "pointer", position: "relative" }} // position relative for the menu
                onClick={() => toggleExpand(expense.expenseId)}
              >
                {/* Left: title + meta */}
                <div style={{ minWidth: 0 }}>
                  <div style={{ fontWeight: 600, overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>
                    {expense.name}
                  </div>
                  <div style={{ color: "#6c757d", fontSize: "0.9rem", marginTop: 4 }}>
                    Paid by {payer ? capitalize(payer.username) : "Unknown"}
                  </div>
                </div>

                {/* Right: amount (flush-right) */}
                <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
                  <div style={{ fontWeight: 700, minWidth: RIGHT_AMOUNT_MIN_WIDTH, textAlign: "right" }}>
                    ${Number(expense.amount || 0).toFixed(2)}
                  </div>

                  {/* Pencil options button */}
                  <div style={{ position: "relative" }}>
                    <button
                      className="btn btn-link p-2"
                      aria-label="Options"
                      onClick={(e) => {
                        e.stopPropagation();
                        setOpenMenuId((prev) => (prev === expense.expenseId ? null : expense.expenseId));
                      }}
                    >
                      <Pencil size={18} />
                    </button>

                    {isMenuOpen && (
                      <div
                        onClick={(e) => e.stopPropagation()} // prevent document click from closing immediately
                        style={{
                          position: "absolute",
                          right: 0,
                          top: "calc(100% + 6px)",
                          background: "#fff",
                          border: "1px solid rgba(0,0,0,0.12)",
                          borderRadius: 6,
                          boxShadow: "0 6px 18px rgba(0,0,0,0.08)",
                          zIndex: 1200,
                          minWidth: 140,
                          padding: 8
                        }}
                      >
                        {/* Option: Edit */}
                        <button
                          onClick={(e) => {
                            e.stopPropagation();
                            setOpenMenuId(null);
                            if (typeof onEditExpense === "function") onEditExpense(expense);
                          }}
                          style={{
                            display: "flex",
                            alignItems: "center",
                            justifyContent: "space-between",
                            gap: 8,
                            width: "100%",
                            padding: "6px 8px",
                            background: "transparent",
                            border: "none",
                            color: "#333",
                            cursor: "pointer",
                            textAlign: "left",
                            marginBottom: 6
                          }}
                        >
        
                          <span style={{ fontWeight: 600 }}>Edit</span>
                            <Pencil size={16} />
                        </button>
                        {/* Option: Delete as red text + red trash icon (no red button background) */}
                        <button
                          onClick={(e) => {
                            e.stopPropagation();
                            handleDelete(expense.expenseId);
                          }}
                          style={{
                            display: "flex",
                            alignItems: "center",
                            justifyContent: "space-between", // align label left, icon right
                            width: "100%",
                            padding: "6px 8px",
                            background: "transparent",
                            border: "none",
                            color: "#dc3545", // bootstrap danger color
                            cursor: "pointer",
                            textAlign: "left"
                          }}
                        >
                          <span style={{ fontWeight: 600 }}>Delete</span>
                            <Trash size={16} />
                        </button>
                      </div>
                    )}
                  </div>
                </div>
              </div>

              {isExpanded && (
                <div className="p-2 bg-light" style={{ paddingLeft: 12, paddingRight: 12 }}>
                  <div className="split-list" style={{ paddingLeft: 12, marginTop: 8 }}>
                    <strong>Splits:</strong>
                    {tripMembers.map((member) => {
                       // normalize types when matching IDs
                       const split = (expense.expenseSplits || []).find((s) => Number(s.userId) === Number(member.userId));
                       const included = Boolean(split && split.included);
                       return (
                         <div key={member.userId} className="split-row d-flex justify-content-between" style={{ padding: "4px 0" }}>
                          <span className="split-name">{capitalize(member.username)}</span>
                           {split ? (
                             included ? (
                               <span className="split-value" style={{ paddingRight: 62 }}>{Number(split.amount || 0).toFixed(2)}</span>
                             ) : (
                               <span className="split-value text-muted" style={{ paddingRight: 62 }}>excluded</span>
                             )
                           ) : (
                             <span className="split-value text-muted" style={{ paddingRight: 62 }}>excluded</span>
                           )}
                         </div>
                       );
                     })}
                  </div>
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}