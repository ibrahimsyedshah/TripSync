import React, { useState, useEffect } from "react";
import { Calendar as RBC, dateFnsLocalizer } from "react-big-calendar";
import { format, parse, startOfWeek, getDay } from "date-fns";
import enAU from "date-fns/locale/en-AU";
import "react-big-calendar/lib/css/react-big-calendar.css";

const locales = { "en-AU": enAU };
const localizer = dateFnsLocalizer({
  format,
  parse,
  startOfWeek: () => startOfWeek(new Date(), { weekStartsOn: 1 }),
  getDay,
  locales,
});

const BASE_URL = "http://localhost:8081/api";

export default function CalendarPage({ tripId }) {
  const [events, setEvents] = useState([]);

  // ✅ Load events
  useEffect(() => {
    if (!tripId) return;

    const fetchEvents = async () => {
      try {
        const response = await fetch(`${BASE_URL}/trip/${tripId}/calendar-events`);
        if (response.ok) {
          const data = await response.json();
          const formatted = data.map((event) => ({
            ...event,
            start: new Date(event.start),
            end: new Date(event.endTime), // ✅ backend field name is endTime
          }));
          setEvents(formatted);
        } else {
          console.error("Failed to load events:", response.status);
        }
      } catch (err) {
        console.error("Error fetching events:", err);
      }
    };

    fetchEvents();
  }, [tripId]);

  // ✅ Add event
  const handleSelectSlot = async ({ start, end }) => {
    const title = window.prompt("Event title:");
    if (!title) return;

    try {
      const response = await fetch(`${BASE_URL}/trip/${tripId}/calendar-events`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          title,
          start,
          endTime: end, // ✅ backend expects `endTime`
        }),
      });

      if (response.ok) {
        const savedEvent = await response.json();
        savedEvent.start = new Date(savedEvent.start);
        savedEvent.end = new Date(savedEvent.endTime);
        setEvents((prev) => [...prev, savedEvent]);
      } else {
        console.error("Failed to save event:", response.status);
      }
    } catch (err) {
      console.error("Error saving event:", err);
    }
  };

  // ✅ Delete event
  const handleSelectEvent = async (event) => {
    const confirmDelete = window.confirm(`Delete event "${event.title}"?`);
    if (!confirmDelete) return;

    try {
      const response = await fetch(`${BASE_URL}/trip/${tripId}/calendar-events/${event.id}`, {
        method: "DELETE",
      });

      if (response.ok) {
        setEvents((prev) => prev.filter((e) => e.id !== event.id));
      } else {
        console.error("Failed to delete event:", response.status);
      }
    } catch (err) {
      console.error("Error deleting event:", err);
    }
  };

  return (
    <div
      style={{
        height: "70vh",
        background: "white",
        borderRadius: "12px",
        padding: "16px",
      }}
    >
      <RBC
        localizer={localizer}
        events={events}
        startAccessor="start"
        endAccessor="end"
        selectable
        onSelectSlot={handleSelectSlot}
        onSelectEvent={handleSelectEvent}
        defaultView="month"
        views={["month", "week", "day"]}
        popup
        style={{ height: "100%" }}
      />
    </div>
  );
}
