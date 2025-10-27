import React, { useState, useEffect } from "react";
import { Pencil, Trash, ChevronDown, ChevronRight } from "lucide-react";

// helper to capitalise first letter
const capitalize = (s) => (typeof s === "string" && s.length > 0) ? s.charAt(0).toUpperCase() + s.slice(1) : s;

const BASE_URL = "http://localhost:8081/api";

export default function Expenses({ expenses, tripId, setExpenses, tripMembers, onEditExpense }) {
  // state to track which expense is expanded
  const [expandedExpenseId, setExpandedExpenseId] = useState(null);
  // state to track which expense's menu is open
  const [openMenuId, setOpenMenuId] = useState(null);

  // close menus when clicking outside
  useEffect(() => {
    const handleDocClick = () => setOpenMenuId(null);
    document.addEventListener("click", handleDocClick);
    return () => document.removeEventListener("click", handleDocClick);
  }, []);

  // handle deleting an expense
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

  // toggle expand/collapse of an expense
  const toggleExpand = (id) => {
    setExpandedExpenseId((prev) => (prev === id ? null : id));
  };

  // layout constants to keep alignment consistent
  const RIGHT_AMOUNT_MIN_WIDTH = 90;
  
  // Calculate balances for each member
  const balances = {};
  // Initialize balances
  (tripMembers || []).forEach(m => {
    balances[m.userId] = 0;
  });

  // Calculate balances
  (expenses || []).forEach(expense => {
    const {paidByUserId, amount, expenseSplits} = expense;
    if (balances[paidByUserId] !== undefined) {
      balances[paidByUserId] += Number(amount || 0);
    }
    (expenseSplits || []).forEach((split) => {
      const { userId, included, amount: splitAmount } = split;
      if (included && balances[userId] !== undefined) {
        balances[userId] -= Number(splitAmount || 0);
      }
    });
  });

  // Prepare member balances for display
  const memberBalances = Object.entries(balances).map(([userId, balance]) => {
    const member = tripMembers.find((m) => Number(m.userId) === Number(userId));
    return {
      userId,
      username: member ? member.username : "Unknown",
      isActive: member ? member.active : false,
      balance,
    };
  });

  // Simplify debts
  const simplifiedDebts = {};
  Object.keys(balances).forEach(userId => simplifiedDebts[userId] = []);

  // Separate debtors and creditors
  const debtors = [];
  const creditors = [];
  Object.entries(balances).forEach(([userId, balance]) => {
    if (balance < 0) debtors.push({ userId, balance: -balance });
    else if (balance > 0) creditors.push({ userId, balance });
  });

  // Net debts
  debtors.forEach(debtor => {
    let debtAmount = debtor.balance;
    for (const creditor of creditors) {
      if (creditor.balance <= 0) continue;
      const payment = Math.min(debtAmount, creditor.balance);
      if (payment > 0) {
        simplifiedDebts[debtor.userId].push({ toUserId: creditor.userId, amount: payment });
        debtAmount -= payment;
        creditor.balance -= payment;
        if (debtAmount <= 0) break;
      }
    }
  });
  // State to track which member's debts are expanded
  const [expandedDebts, setExpandedDebts] = useState({});
  // Toggle expand/collapse of debts for a member
  const toggleDebts = (userId) => {
  setExpandedDebts(prev => ({ ...prev, [userId]: !prev[userId] }));
};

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
                {/* Left: title and paid by */}
                <div style={{ minWidth: 0 }}>
                  <div style={{ fontWeight: 600, overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>
                    {expense.name}
                  </div>
                  <div style={{ color: "#6c757d", fontSize: "0.9rem", marginTop: 4 }}>
                    Paid by {payer ? capitalize(payer.username) : "Unknown"}
                  </div>
                </div>

                {/* Right: expense amount */}
                <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
                  <div style={{ fontWeight: 700, minWidth: RIGHT_AMOUNT_MIN_WIDTH, textAlign: "right" }}>
                    ${Number(expense.amount || 0).toFixed(2)}
                  </div>

                  {/* Options dropdown for editing or deleting expenses */}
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
                        {/* Option: Delete*/}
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
              {/* Expanded area: splits */}
              {isExpanded && (
                <div className="p-2 bg-light" style={{ paddingLeft: 12, paddingRight: 12 }}>
                  <div className="split-list" style={{ paddingLeft: 12, marginTop: 8 }}>
                    <strong>Splits:</strong>
                    {tripMembers
                      // Show all members who are active or included in this expense
                      // This way, inactive members who are excluded won't show up
                      // This only happens when an expense is created after a member becomes inactive
                      .filter((member) => {
                        const split = (expense.expenseSplits || []).find(
                          (s) => Number(s.userId) === Number(member.userId)
                        );
                        const included = Boolean(split && split.included);
                        return member.active || included;
                      })
                      .map((member) => {
                       const split = (expense.expenseSplits || []).find((s) => Number(s.userId) === Number(member.userId));
                       const included = Boolean(split && split.included);
                       return (
                         <div key={member.userId} className="split-row d-flex justify-content-between" style={{ padding: "4px 0" }}>
                          {/* Left: member name */}
                          <span className="split-name">{capitalize(member.username)}
                            {/* show inactive label if member is inactive */}
                            {!member.active && (
                              <span style={{ fontStyle: "italic", color: "#6c757d", marginLeft: 4 }}>(Inactive)</span>
                            )}
                          </span>
                          {/* Right: split amount or 'excluded' */}
                           {split ? (
                             included ? (
                               <span className="split-value" style={{ paddingRight: 62 }}>${Number(split.amount || 0).toFixed(2)}</span>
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
      <strong>Balances</strong>
      <div className="list-group">
        {memberBalances
          .slice()
          .sort((a, b) => a.username.localeCompare(b.username))
          .map(({ userId, username, isActive, balance }) => (
            <div key={userId} className="mb-2">
              <div
                className="list-group-item d-flex justify-content-between align-items-center py-2 px-3 rounded"
                style={{
                  cursor: simplifiedDebts[userId]?.length > 0 ? "pointer" : "default",
                  opacity: isActive ? 1 : 0.6,
                  fontStyle: isActive ? "normal" : "italic",
                }}
                onClick={() => simplifiedDebts[userId]?.length > 0 && toggleDebts(userId)}
              >
                <span>
                  {capitalize(username)} {!isActive && <span className="text-muted">(inactive)</span>}
                </span>
                <div style={{ display: "flex", alignItems: "center", gap: 6 }}>
                  <span
                    style={{
                      fontWeight: 600,
                      color: balance >= 0 ? "green" : "red",
                      paddingRight: 20,
                    }}
                  >
                    {balance >= 0 ? `+$${balance.toFixed(2)}` : `-$${Math.abs(balance).toFixed(2)}`}
                  </span>

                  {/* Arrow if debts exist */}
                  {simplifiedDebts[userId]?.length > 0 ? (
                    expandedDebts[userId] ? (
                      <ChevronDown size={16} />
                    ) : (
                      <ChevronRight size={16} />
                    )
                  ) : (
                    <span style={{ width: 16 }} />
                  )}
                  <span style={{ paddingRight: 6 }}></span>
                </div>
              </div>

              {expandedDebts[userId] && simplifiedDebts[userId].length > 0 && (
                <div className="list-group list-group-flush">
                  {simplifiedDebts[userId]
                    .slice()
                    .sort((a, b) => {
                      const userA = tripMembers.find(m => Number(m.userId) === Number(a.toUserId));
                      const userB = tripMembers.find(m => Number(m.userId) === Number(b.toUserId));
                      const nameA = userA ? userA.username.toLowerCase() : '';
                      const nameB = userB ? userB.username.toLowerCase() : '';
                      return nameA.localeCompare(nameB);
                    })
                    .map(({ toUserId, amount }, idx) => {
                      const toMember = tripMembers.find(m => Number(m.userId) === Number(toUserId));
                      return (
                        <div key={idx} className="list-group-item py-1 px-4 text-muted" style={{ fontSize: '0.9rem' }}>
                          Owes {toMember ? capitalize(toMember.username) : 'Unknown'}: ${amount.toFixed(2)}
                        </div>
                      );
                    })}
                </div>
              )}
            </div>
          ))
        }
      </div>
    </div>
  );
}