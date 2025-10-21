import React, { useState } from "react";

const BASE_URL = "http://localhost:8081/api";

export default function Expenses({expenses, tripId, setExpenses}) {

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
                    <div
                        key={expense.expenseId}
                        className="list-group-item d-flex justify-content-between align-items-center py-2 px-3"
                    >
                        <div>
                            {expense.name} - {expense.amount} - {expense.isPaid ? "Paid" : "Not Paid"}
                        </div>
                        <button
                            className="btn btn-sm btn-danger"
                            onClick={() => handleDelete(expense.expenseId)}
                        >
                            Delete
                        </button>
                    </div>
                ))}
            </div>
        </div>
    )
}