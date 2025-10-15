package au.edu.sydney.elec5619.tripsync.controller;

import au.edu.sydney.elec5619.tripsync.model.CalendarEvent;
import au.edu.sydney.elec5619.tripsync.model.Trip;
import au.edu.sydney.elec5619.tripsync.repository.CalendarEventRepository;
import au.edu.sydney.elec5619.tripsync.repository.TripRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trip/{tripId}/calendar-events") // ✅ match frontend
@CrossOrigin(origins = "*")
public class CalendarEventController {

    private final CalendarEventRepository eventRepository;
    private final TripRepository tripRepository;

    public CalendarEventController(CalendarEventRepository eventRepository, TripRepository tripRepository) {
        this.eventRepository = eventRepository;
        this.tripRepository = tripRepository;
    }

    @GetMapping
    public List<CalendarEvent> getEvents(@PathVariable Long tripId) {
        return eventRepository.findByTripTripId(tripId);
    }

    @PostMapping
    public CalendarEvent addEvent(@PathVariable Long tripId, @RequestBody CalendarEvent event) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));
        event.setTrip(trip);
        return eventRepository.save(event);
    }

    @DeleteMapping("/{eventId}")
    public void deleteEvent(@PathVariable Long tripId, @PathVariable Long eventId) {
        CalendarEvent event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        eventRepository.delete(event);
    }

}
