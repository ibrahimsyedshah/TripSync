import React, { useState } from "react";

export default function Expenses({expenses}) {

    return (
        <div className="border rounded p-3">
            <div className="d-flex justify-content-between align-items-center mb-2">
                <strong>List of expenses</strong>
                <button className="btn btn-link p-0 text-decoration-none" data-bs-toggle="modal" data-bs-target="#addExpenseModal">
                    + Add Expense
                </button>
            </div>

            <div className="list-group">
                {expenses.map((expense, index) => (
                    <div
                        key={index}
                        className="list-group-item py-2 px-3"
                    >
                        {expense.name} - {expense.amount} - {expense.isPaid ? "Paid" : "Not Paid"}
                    </div>
                ))}
            </div>
        </div>
    )
}