import React, { useState, useEffect } from "react";
import { Pencil } from "lucide-react";
import { useAuth } from "../AuthContext";

export default function Profile() {
  const { user } = useAuth(); // Logged-in user
  const [profile, setProfile] = useState({
    username: "",
    email: "",
    profilePic: "",
  });

  const [editing, setEditing] = useState({
    username: false,
    email: false,
    profilePic: false,
  });

  const [showPasswordModal, setShowPasswordModal] = useState(false);
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");

  // Populate profile with user data on mount
  useEffect(() => {
    if (user) {
      setProfile({
        username: user.username || "",
        email: user.email || "",
        profilePic: user.profilePicture || "",
      });
    }
  }, [user]);

  const handleEdit = (field) => {
    setEditing((prev) => ({ ...prev, [field]: !prev[field] }));
  };

  const handleChange = (field, value) => {
    setProfile((prev) => ({ ...prev, [field]: value }));
  };

  const handleSave = (field) => {
    // Here you would call your API to save updates
    setEditing((prev) => ({ ...prev, [field]: false }));
    alert(`${field} updated successfully!`);
  };

  const handlePasswordChange = (e) => {
    e.preventDefault();
    if (newPassword !== confirmPassword) {
      alert("Passwords do not match");
      return;
    }
    alert("Password changed successfully!");
    setShowPasswordModal(false);
    setNewPassword("");
    setConfirmPassword("");
  };

  return (
    <div className="container mt-5 pt-5 page-surface" style={{ maxWidth: 600 }}>
      <h2 className="mb-4 text-center">Profile</h2>

      {/* Profile Picture (URL input) */}
      <div className="mb-3 position-relative">
        <label className="form-label">Profile Picture URL</label>
        <div className="d-flex align-items-center">
          <input
            type="text"
            className="form-control"
            value={profile.profilePic}
            onChange={(e) => handleChange("profilePic", e.target.value)}
            disabled={!editing.profilePic}
            style={{
              cursor: editing.profilePic ? "text" : "not-allowed",
              backgroundColor: editing.profilePic ? "white" : "#f9f9f9",
            }}
            placeholder="Enter image URL"
          />
          <button
            type="button"
            className="btn btn-link p-2"
            onClick={() => handleEdit("profilePic")}
            title="Edit Profile Picture"
          >
            <Pencil size={18} />
          </button>
          {editing.profilePic && (
            <button
              className="btn btn-success btn-sm ms-2"
              onClick={() => handleSave("profilePic")}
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
                  <button
                    type="submit"
                    className="btn btn-primary"
                  >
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