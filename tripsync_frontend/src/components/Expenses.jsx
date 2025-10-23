import React, { useState } from "react";

// helper to capitalise first letter
const capitalize = (s) => (typeof s === "string" && s.length > 0) ? s.charAt(0).toUpperCase() + s.slice(1) : s;

const BASE_URL = "http://localhost:8081/api";

export default function Expenses({ expenses, tripId, setExpenses, tripMembers }) {
  const [expandedExpenseId, setExpandedExpenseId] = useState(null);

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
    }
  };

  const toggleExpand = (id) => {
    setExpandedExpenseId((prev) => (prev === id ? null : id));
  };

  // layout constants to keep alignment consistent
  const ARROW_WIDTH = 28;
  const ARROW_GAP = 8;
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

          return (
            <div key={expense.expenseId} className="mb-2 border rounded">
              <div
                className="list-group-item d-flex justify-content-between align-items-start py-2 px-3"
                style={{ cursor: "pointer" }}
                onClick={() => toggleExpand(expense.expenseId)}
              >
                {/* Left: Arrow + title */}
                <div style={{ display: "flex", alignItems: "flex-start", gap: ARROW_GAP, minWidth: 0, flex: 1 }}>
                  {/* <div
                    style={{
                      width: ARROW_WIDTH,
                      textAlign: "center",
                      fontSize: 14,
                      color: "#333",
                      userSelect: "none",
                      marginTop: 2
                    }}
                    aria-hidden
                  >
                    {isExpanded ? "▲" : "▼"}
                  </div> */}

                  <div style={{ minWidth: 0 }}>
                    <div style={{ fontWeight: 600, overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>
                      {expense.name}
                    </div>
                    <div style={{ color: "#6c757d", fontSize: "0.9rem", marginTop: 4 }}>
                      Paid by {payer ? capitalize(payer.username) : "Unknown"}
                    </div>
                  </div>
                </div>

                {/* Right: amount aligned flush-right */}
                <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
                  <div style={{ fontWeight: 700, minWidth: RIGHT_AMOUNT_MIN_WIDTH, textAlign: "right" }}>
                    ${Number(expense.amount || 0).toFixed(2)}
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
                               <span className="split-value">{Number(split.amount || 0).toFixed(2)}</span>
                             ) : (
                               <span className="split-value text-muted">excluded</span>
                             )
                           ) : (
                             <span className="split-value text-muted">excluded</span>
                           )}
                         </div>
                       );
                     })}
                  </div>
                </div>
              )}

              <div className="p-2 d-flex justify-content-end">
                <button
                  className="btn btn-sm btn-danger"
                  onClick={(e) => {
                    e.stopPropagation(); // prevent toggling expand when deleting
                    handleDelete(expense.expenseId);
                  }}
                >
                  Delete
                </button>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}