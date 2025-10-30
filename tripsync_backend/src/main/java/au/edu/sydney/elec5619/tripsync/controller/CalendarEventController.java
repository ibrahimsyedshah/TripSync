package au.edu.sydney.elec5619.tripsync.controller;

import au.edu.sydney.elec5619.tripsync.model.CalendarEvent;
import au.edu.sydney.elec5619.tripsync.model.Trip;
import au.edu.sydney.elec5619.tripsync.repository.CalendarEventRepository;
import au.edu.sydney.elec5619.tripsync.repository.TripRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/trip/{tripId}/calendar-events")
@CrossOrigin(origins = "*")
public class CalendarEventController {

    private final CalendarEventRepository eventRepository;
    private final TripRepository tripRepository;

    public CalendarEventController(CalendarEventRepository eventRepository, TripRepository tripRepository) {
        this.eventRepository = eventRepository;
        this.tripRepository = tripRepository;
    }

    // ✅ Get all events for a trip
    @GetMapping
    public List<CalendarEvent> getEvents(@PathVariable("tripId") Long tripId) {
        return eventRepository.findByTripTripId(tripId);
    }

    // ✅ Add a new event
    @PostMapping
    public CalendarEvent addEvent(@PathVariable("tripId") Long tripId, @RequestBody CalendarEvent event) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));
        event.setTrip(trip);

        // Default endTime = start + 1 hour if not provided
        if (event.getEndTime() == null && event.getStart() != null) {
            event.setEndTime(event.getStart().plusHours(1));
        }

        return eventRepository.save(event);
    }

    // ✅ Delete event
    @DeleteMapping("/{eventId}")
    public void deleteEvent(@PathVariable("tripId") Long tripId, @PathVariable("eventId") Long eventId) {
        CalendarEvent event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        eventRepository.delete(event);
    }

    // ✅ Export all events for a trip as an .ics file (Google/Outlook compatible)
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportCalendar(@PathVariable("tripId") Long tripId) {
        List<CalendarEvent> events = eventRepository.findByTripTripId(tripId);

        // ✅ Use Australia/Sydney timezone
        ZoneId zone = ZoneId.of("Australia/Sydney");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");

        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN:VCALENDAR\n");
        sb.append("VERSION:2.0\n");
        sb.append("PRODID:-//TripSync//EN\n");
        sb.append("X-WR-TIMEZONE:Australia/Sydney\n");

        for (CalendarEvent event : events) {
            if (event.getStart() == null) continue;

            sb.append("BEGIN:VEVENT\n");
            sb.append("SUMMARY:").append(event.getTitle() != null ? event.getTitle() : "Untitled Event").append("\n");

            var startZoned = event.getStart().atZone(zone);
            var endZoned = (event.getEndTime() != null)
                    ? event.getEndTime().atZone(zone)
                    : event.getStart().plusHours(1).atZone(zone);

            // ✅ Correct local time representation
            sb.append("DTSTART;TZID=Australia/Sydney:")
                    .append(startZoned.format(formatter)).append("\n");
            sb.append("DTEND;TZID=Australia/Sydney:")
                    .append(endZoned.format(formatter)).append("\n");

            sb.append("END:VEVENT\n");
        }

        sb.append("END:VCALENDAR\n");

        byte[] content = sb.toString().getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=trip_calendar.ics")
                .contentType(MediaType.parseMediaType("text/calendar"))
                .body(content);
    }
}
