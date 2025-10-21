import React, { useState } from "react";

export default function TextInput({label, placeholder, value, type, onChange, required = false}) {

    const handleChange = (e) => onChange?.(e.target.value);

    return (
        <div>
            <label className="form-label">{label}</label>
            <input
            type={type}
            className="form-control"
            placeholder={placeholder}
            value={value ?? ""}
            onChange={handleChange}
            required={required} />
        </div>
    )
}