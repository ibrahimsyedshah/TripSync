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

export default function CalendarPage({ tripId }) {
  const storageKey = `calendar_events_trip_${tripId}`;
  const [events, setEvents] = useState([]);

  useEffect(() => {
    const saved = localStorage.getItem(storageKey);
    if (saved) {
      try {
        setEvents(JSON.parse(saved));
      } catch (err) {
        console.error("Failed to parse saved events:", err);
      }
    }
  }, [storageKey]);

  useEffect(() => {
    localStorage.setItem(storageKey, JSON.stringify(events));
  }, [events, storageKey]);

  const handleSelectSlot = ({ start, end }) => {
    const title = window.prompt("Event title:");
    if (title) {
      setEvents([...events, { start, end, title }]);
    }
  };

  return (
    <div style={{ height: "70vh", background: "white", borderRadius: "12px", padding: "16px" }}>
      <RBC
        localizer={localizer}
        events={events}
        startAccessor="start"
        endAccessor="end"
        selectable
        onSelectSlot={handleSelectSlot}
        defaultView="month"
        views={["month", "week", "day"]}
        popup
        style={{ height: "100%" }}
      />
    </div>
  );
}
