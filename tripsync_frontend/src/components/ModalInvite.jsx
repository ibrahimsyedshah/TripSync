import React, { useState } from "react";

export default function ModalInvite({ onSubmit }) {
  const [emails, setEmails] = useState([""]);

  const handleEmailChange = (index, value) => {
    const updated = [...emails];
    updated[index] = value;
    setEmails(updated);
  };

  const addEmailField = () => {
    setEmails([...emails, ""]);
  };

  const removeEmailField = (index) => {
    const updated = emails.filter((_, i) => i !== index);
    setEmails(updated);
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    onSubmit(emails);
    setEmails([""])
  };

  return (
    <div className="modal fade" id="inviteModal" tabIndex="-1" aria-hidden="true">
      <div className="modal-dialog">
        <div className="modal-content">
          
          <div className="modal-header">
            <h5 className="modal-title">Invite Members</h5>
            <button type="button" className="btn-close" data-bs-dismiss="modal"></button>
          </div>

          <form onSubmit={handleSubmit}>
            <div className="modal-body">
              {emails.map((email, index) => (
                <div key={index} className="d-flex mb-2">
                  <input
                    type="email"
                    className="form-control"
                    placeholder="Enter email"
                    value={email}
                    required
                    onChange={(e) => handleEmailChange(index, e.target.value)}
                  />
                  {index > 0 && (
                    <button
                      type="button"
                      className="btn btn-danger ms-2"
                      onClick={() => removeEmailField(index)}
                    >
                      ×
                    </button>
                  )}
                </div>
              ))}

              <button type="button" className="btn btn-link" onClick={addEmailField}>
                + Add another email
              </button>
            </div>

            <div className="modal-footer">
              <button type="submit" className="btn btn-primary" data-bs-dismiss="modal">Add</button>
              <button type="button" className="btn btn-secondary" data-bs-dismiss="modal">
                Cancel
              </button>
            </div>
          </form>

        </div>
      </div>
    </div>
  );
}