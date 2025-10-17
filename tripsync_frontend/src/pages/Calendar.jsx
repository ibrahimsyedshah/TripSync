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

export default function CalendarPage({ tripId, refreshTrigger }) {
  const [events, setEvents] = useState([]);

  // ✅ Load events whenever tripId or refreshTrigger changes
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
            end: new Date(event.endTime),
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
  }, [tripId, refreshTrigger]);

  // ✅ Export calendar as .ics
  const handleExportCalendar = async () => {
    if (!tripId) return;

    try {
      const response = await fetch(`${BASE_URL}/trip/${tripId}/calendar-events/export`);
      if (!response.ok) {
        console.error("Failed to export calendar");
        return;
      }

      const blob = await response.blob();
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = "trip_calendar.ics";
      link.click();
      window.URL.revokeObjectURL(url);
    } catch (err) {
      console.error("Error exporting calendar:", err);
    }
  };

  return (
    <div
      style={{
        height: "72vh",
        background: "white",
        borderRadius: "12px",
        padding: "16px",
        display: "flex",
        flexDirection: "column",
        justifyContent: "space-between",
      }}
    >
      {/* calendar*/}
      <div style={{ flex: 1 }}>
        <RBC
          localizer={localizer}
          events={events}
          startAccessor="start"
          endAccessor="end"
          selectable={false}
          defaultView="month"
          views={["month", "week", "day"]}
          popup
          style={{ height: "100%" }}
        />
      </div>

      {/* export button*/}
      <div
        style={{
          marginTop: "5px",
          marginBottom: "0px",
          display: "flex",
          justifyContent: "center",
        }}
      >
        <button
          onClick={handleExportCalendar}
          className="btn btn-outline-primary"
          style={{
            padding: "5px 40px",
            fontSize: "0.8rem",
            borderRadius: "20px",
            width: "fit-content",
          }}
        >
          📤 Export Calendar
        </button>
      </div>
    </div>
  );
}
