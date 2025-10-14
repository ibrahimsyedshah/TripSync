import React, { useState, useEffect } from "react";
import { Pencil } from "lucide-react";
import { useAuth } from "../AuthContext";

export default function Profile() {
  const { user, signIn } = useAuth(); // Logged-in user
  const [profile, setProfile] = useState({
    username: "",
    email: "",
    profilePicture: "",
  });

  const [editing, setEditing] = useState({
    username: false,
    email: false,
    profilePicture: false,
  });

  const [showPasswordModal, setShowPasswordModal] = useState(false);
  const [currentPassword, setCurrentPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");

  // Populate profile with user data on mount
  useEffect(() => {
    console.log("Logged-in user:", user);
    if (user) {
      setProfile({
        username: user.username || "",
        email: user.email || "",
        profilePicture: user.profilePicture || "",
      });
    }
  }, [user]);
  const handleEdit = (field) => {
    setEditing((prev) => ({ ...prev, [field]: !prev[field] }));
  };

  const handleChange = (field, value) => {
    setProfile((prev) => ({ ...prev, [field]: value }));
  };

  const handleSave = async (field) => {
  if (!user || !user.userId) {
    alert("User not logged in");
    return;
  }

  let url = `http://localhost:8081/api/users/${user.userId}`;
  let body = {};

  if (field === "username") {
    url += "/username";
    body = { username: profile.username };
  } else if (field === "email") {
    url += "/email";
    body = { email: profile.email };
  } else if (field === "profilePicture") {
    url += "/profile-picture";
    body = { profilePicture: profile.profilePicture };
  }

  try {
    const response = await fetch(url, {
      method: "PATCH",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(body),
    });

    const data = await response.json();

    if (!response.ok) {
      throw new Error(data.error || "Update failed");
    }

    // Update local profile state
    setProfile((prev) => ({ ...prev, [field]: data[field] }));

    // Update auth context so all components see the new value
    signIn({ ...user, [field]: data[field] });

    setEditing((prev) => ({ ...prev, [field]: false }));
    alert(`${field} updated successfully!`);
  } catch (error) {
    alert(`Error updating ${field}: ${error.message}`);
  }
};

  const handlePasswordChange = async (e) => {
    e.preventDefault();
    if (newPassword !== confirmPassword) {
      alert("Passwords do not match");
      return;
    }

    if (!user || !user.userId) {
      alert("User not logged in");
      return;
    }

    try {
      const response = await fetch(
        `http://localhost:8081/api/users/${user.userId}/password`,
        {
          method: "PATCH",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify({
            oldPassword: currentPassword, // Replace with actual old password later
            newPassword: newPassword,
          }),
        }
      );

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.error || "Password update failed");
      }

      alert("Password changed successfully!");
      setShowPasswordModal(false);
      setNewPassword("");
      setCurrentPassword("");
      setConfirmPassword("");
    } catch (error) {
      alert(`Error: ${error.message}`);
    }
  };

  return (
    <div className="container mt-5 pt-5 page-surface" style={{ maxWidth: 600 }}>
      {/* Profile Image */}
      <div className="text-center mb-4">
        <img
          src={
            profile.profilePicture ||
            "https://static.vecteezy.com/system/resources/thumbnails/003/337/584/small_2x/default-avatar-photo-placeholder-profile-icon-vector.jpg"
          } // placeholder if no image
          alt="Profile"
          style={{
            width: 120,
            height: 120,
            borderRadius: "50%",
            objectFit: "cover",
            border: "2px solid #ccc",
          }}
        />
      </div>
      <h2 className="mb-4 text-center">{profile.username || "Profile"}</h2>

      {/* Profile Picture (URL input) */}
      <div className="mb-3 position-relative">
        <label className="form-label">Profile Picture URL</label>
        <div className="d-flex align-items-center">
          <input
            type="text"
            className="form-control"
            value={profile.profilePicture}
            onChange={(e) => handleChange("profilePicture", e.target.value)}
            disabled={!editing.profilePicture}
            style={{
              cursor: editing.profilePicture ? "text" : "not-allowed",
              backgroundColor: editing.profilePicture ? "white" : "#f9f9f9",
            }}
            placeholder="Enter image URL"
          />
          <button
            type="button"
            className="btn btn-link p-2"
            onClick={() => handleEdit("profilePicture")}
            title="Edit Profile Picture"
          >
            <Pencil size={18} />
          </button>
          {editing.profilePicture && (
            <button
              className="btn btn-success btn-sm ms-2"
              onClick={() => handleSave("profilePicture")}
            >
              Save
            </button>
          )}
        </div>
      </div>

      {/* Username Field */}
      <div className="mb-3 position-relative">
        <label className="form-label">Username</label>
        <div className="d-flex align-items-center">
          <input
            type="text"
            className="form-control"
            value={profile.username}
            onChange={(e) => handleChange("username", e.target.value)}
            disabled={!editing.username}
            style={{
              cursor: editing.username ? "text" : "not-allowed",
              backgroundColor: editing.username ? "white" : "#f9f9f9",
            }}
          />
          <button
            type="button"
            className="btn btn-link p-2"
            onClick={() => handleEdit("username")}
            title="Edit Username"
          >
            <Pencil size={18} />
          </button>
          {editing.username && (
            <button
              className="btn btn-success btn-sm ms-2"
              onClick={() => handleSave("username")}
            >
              Save
            </button>
          )}
        </div>
      </div>

      {/* Email Field */}
      <div className="mb-3 position-relative">
        <label className="form-label">Email</label>
        <div className="d-flex align-items-center">
          <input
            type="email"
            className="form-control"
            value={profile.email}
            onChange={(e) => handleChange("email", e.target.value)}
            disabled={!editing.email}
            style={{
              cursor: editing.email ? "text" : "not-allowed",
              backgroundColor: editing.email ? "white" : "#f9f9f9",
            }}
          />
          <button
            type="button"
            className="btn btn-link p-2"
            onClick={() => handleEdit("email")}
            title="Edit Email"
          >
            <Pencil size={18} />
          </button>
          {editing.email && (
            <button
              className="btn btn-success btn-sm ms-2"
              onClick={() => handleSave("email")}
            >
              Save
            </button>
          )}
        </div>
      </div>

      {/* Change Password */}
      <div className="mt-4 text-center">
        <button
          className="btn btn-secondary"
          onClick={() => setShowPasswordModal(true)}
        >
          Change Password
        </button>
      </div>

      {/* Password Modal */}
      {showPasswordModal && (
        <div
          className="modal fade show"
          style={{
            display: "block",
            backgroundColor: "rgba(0,0,0,0.5)",
          }}
        >
          <div className="modal-dialog">
            <div className="modal-content">
              <form onSubmit={handlePasswordChange}>
                <div className="modal-header">
                  <h5 className="modal-title">Change Password</h5>
                  <button
                    type="button"
                    className="btn-close"
                    onClick={() => setShowPasswordModal(false)}
                  ></button>
                </div>
                <div className="modal-body">
                  <div className="mb-3">
                    <label className="form-label">Current Password</label>
                    <input
                      type="password"
                      className="form-control"
                      value={currentPassword}
                      onChange={(e) => setCurrentPassword(e.target.value)}
                      required
                    />
                  </div>

                  <div className="mb-3">
                    <label className="form-label">New Password</label>
                    <input
                      type="password"
                      className="form-control"
                      value={newPassword}
                      onChange={(e) => setNewPassword(e.target.value)}
                      required
                    />
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Confirm Password</label>
                    <input
                      type="password"
                      className="form-control"
                      value={confirmPassword}
                      onChange={(e) => setConfirmPassword(e.target.value)}
                      required
                    />
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="submit" className="btn btn-primary">
                    Update Password
                  </button>
                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={() => setShowPasswordModal(false)}
                  >
                    Cancel
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
