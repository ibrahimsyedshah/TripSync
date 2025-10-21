import React, { useState } from "react";

const BASE_URL = "http://localhost:8081/api";

export default function Expenses({expenses, tripId, setExpenses, tripMembers}) {
    const [expandedExpenseId, setExpandedExpenseId] = useState(null);

    const handleDelete = async (expenseId) => {
        const confirm = window.confirm("Are you sure you want to delete this expense?");
        if (!confirm) return;
        try {
            const res = await fetch(`${BASE_URL}/trip/${tripId}/expenses/${expenseId}`, {
                method: "DELETE",
            });

            if (res.ok) {
                setExpenses((prev) => prev.filter((a) => a.expenseId !== expenseId));
            } else {
                console.error("Failed to delete expense");
            }
        } catch (err) {
            console.error("Error deleting itinerary:", err);
        }
    };

    const toggleExpand = (id) => {
        setExpandedExpenseId(prev => (prev === id ? null : id));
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
                {expenses.map((expense) => (
                    <div key={expense.expenseId} className="mb-2 border rounded">
                        <div
                            className="list-group-item d-flex justify-content-between align-items-center py-2 px-3"
                            style={{ cursor: "pointer" }}
                            onClick={() => toggleExpand(expense.expenseId)}
                        >
                            <div>
                                {expense.name} - ${Number(expense.amount).toFixed(2)}
                            </div>
                            <div>{expandedExpenseId === expense.expenseId ? "▲" : "▼"}</div>
                        </div>

                        {expandedExpenseId === expense.expenseId && (
                            <div className="p-2 bg-light">
                                <strong>Splits:</strong>
                                <ul className="list-group list-group-flush mt-1">
                                    {expense.expenseSplits.map((split) => {
                                        const member = tripMembers?.find(m => m.userId === split.userId);
                                        return (
                                            <li key={split.userId} className="list-group-item d-flex justify-content-between py-1 px-2">
                                                <span>{member?.username || `User ${split.userId}`}</span>
                                                <span>${Number(split.amount).toFixed(2)}</span>
                                            </li>
                                        );
                                    })}
                                </ul>
                            </div>
                        )}

                        <div className="p-2 d-flex justify-content-end">
                            <button
                                className="btn btn-sm btn-danger"
                                onClick={() => handleDelete(expense.expenseId)}
                            >
                                Delete
                            </button>
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
}