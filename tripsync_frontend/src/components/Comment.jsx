import React, { useEffect, useState } from "react";
import { useAuth } from "../AuthContext";
const BASE_URL = "http://localhost:8081/api/trip/"

export default function Comment({trip}) {
  const { user } = useAuth()
  const [comments, setComments] = useState([]);
  const [newComment, setNewComment] = useState("");

  // Fetch all comments
  const fetchComments = async () => {
    if (!trip.tripId) { console.error("No trip id"); return; }
        try {
          const response = await fetch(`${BASE_URL}${trip?.tripId}/comments`, {
            method: 'GET', 
            headers: { 'Content-Type': 'application/json' }})

          if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
          }
          
          const data = await response.json()
          setComments(data)
        }
        catch (error) {
          console.error(error)
        }
    }

  useEffect(() => {
    fetchComments()
  }, [trip.tripId]);

  // Add a new comment
  const handleAddComment = async (e) => {
    e.preventDefault();
    if (!newComment.trim()) return;

    try {
      const response = await fetch(`${BASE_URL}${trip?.tripId}/${user?.userId}/comments`, {
        method: "POST",
        headers: { "Content-Type" : "application/json"},
        body: JSON.stringify({ content : newComment })
      })

      if (response.ok) {
        const data = await response.json()
        console.log("New comment: " + data)
        setComments((prev) => [...prev, data])
        setNewComment("")
      }
      else {
        alert("Failed to add a new comment")
      }
    }
    catch (error) {
      console.log(error)
      alert("Something went wrong with your request")
    }
  };

  return (
    <div
      className="card"
      style={{
        display: "flex",
        flexDirection: "column",
      }}
    >
      <div className="card-body d-flex flex-column">

        {/* All comments section */}
        <div
          className="flex-grow-1 overflow-auto mb-2"
          style={{ maxHeight: "400px" }}
        >
          {comments.map((comment, index) => (
            <div key={index} className="mb-2">
              <strong>{comment.username}</strong>
              <div>{comment.content}</div>
            </div>
          ))}
        </div>

        {/* Add comment text field */}
        <form onSubmit={handleAddComment} className="mt-auto">
          <input
            type="text"
            className="form-control"
            placeholder="Add a comment..."
            value={newComment}
            onChange={(e) => setNewComment(e.target.value)}
          />
        </form>
      </div>
    </div>
  );
}