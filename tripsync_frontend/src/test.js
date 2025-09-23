import React, { useState, useEffect } from "react";

const BASE_URL = "http://localhost:8081/api/users";

export default function Test() {
  const [users, setUsers] = useState([]);
  const [email, setEmail] = useState("");
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [profilePicture, setProfilePicture] = useState("");

  // Fetch all users on load
  useEffect(() => {
    fetchUsers();
  }, []);

  const fetchUsers = async () => {
    const res = await fetch(BASE_URL);
    const data = await res.json();
    setUsers(data);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const newUser = { email, username, password, profilePicture };
    const res = await fetch(BASE_URL, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(newUser),
    });
    const addedUser = await res.json();
    setUsers([...users, addedUser]); // update list
    setEmail(""); setUsername(""); setPassword(""); setProfilePicture(""); // clear form
  };

  return (
    <div>
      <h1>TripSync Test</h1>

      <h2>Add User</h2>
      <form onSubmit={handleSubmit}>
        <input
          placeholder="Email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />
        <input
          placeholder="Username"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          required
        />
        <input
          placeholder="Password"
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
        />
        <input
          placeholder="Profile Picture URL"
          value={profilePicture}
          onChange={(e) => setProfilePicture(e.target.value)}
        />
        <button type="submit">Add User</button>
      </form>

      <h2>All Users</h2>
      <ul>
        {users.map((user) => (
          <li key={user.userId}>
            {user.username} ({user.email}){" "}
            {user.profilePicture && <img src={user.profilePicture} alt={user.username} width="30" />}
          </li>
        ))}
      </ul>
    </div>
  );
}
