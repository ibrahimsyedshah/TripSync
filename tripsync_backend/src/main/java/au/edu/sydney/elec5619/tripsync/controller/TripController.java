package au.edu.sydney.elec5619.tripsync.controller;

import java.util.List;

import au.edu.sydney.elec5619.tripsync.model.CalendarEvent;
import au.edu.sydney.elec5619.tripsync.model.Expense;
import au.edu.sydney.elec5619.tripsync.model.Itinerary;
import au.edu.sydney.elec5619.tripsync.model.Trip;
import au.edu.sydney.elec5619.tripsync.repository.CalendarEventRepository;
import au.edu.sydney.elec5619.tripsync.repository.TripRepository;

import au.edu.sydney.elec5619.tripsync.service.CommentService;
import au.edu.sydney.elec5619.tripsync.service.ExpenseService;
import au.edu.sydney.elec5619.tripsync.service.ItineraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import au.edu.sydney.elec5619.tripsync.DTO.TripDTO;
import au.edu.sydney.elec5619.tripsync.DTO.TripMemberDTO;
import au.edu.sydney.elec5619.tripsync.DTO.TripMemberRequest;
import au.edu.sydney.elec5619.tripsync.DTO.TripRequest;
import au.edu.sydney.elec5619.tripsync.DTO.ItineraryDTO;
import au.edu.sydney.elec5619.tripsync.DTO.ItineraryRequest;
import au.edu.sydney.elec5619.tripsync.DTO.CommentDTO;
import au.edu.sydney.elec5619.tripsync.DTO.CommentRequest;
import au.edu.sydney.elec5619.tripsync.DTO.ExpenseDTO;
import au.edu.sydney.elec5619.tripsync.DTO.ExpenseRequest;
import au.edu.sydney.elec5619.tripsync.service.TripService;

@RestController
@RequestMapping("/api/trip")
@CrossOrigin(origins = "http://localhost:3000")
public class TripController {

    @Autowired
    private TripService service;

    @Autowired
    private ItineraryService itineraryService;

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private CalendarEventRepository calendarEventRepository;

    // Endpoint to get all trips associated with logged-in user
    @GetMapping("/user/{userId}")
    public List<TripDTO> getTripsByUserId(@PathVariable("userId") Long userId) {
        return service.getTripsByUserId(userId);
    }

    // Endpoint to create a new trip
    @PostMapping("/create")
    public TripDTO create(@RequestBody TripRequest request) {
        return service.create(request);
    }

    // Endpoint to delete a trip
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.remove(id);
        return ResponseEntity.noContent().build();
    }

    // Endpoint to get all members of a given trip
    @GetMapping("/{tripId}/members")
    public ResponseEntity<List<TripMemberDTO>> getTripMembers(@PathVariable("tripId") Long tripId) {
        List<TripMemberDTO> members = service.getTripMembers(tripId);
        return ResponseEntity.ok(members);
    }

    // Endpoint to get all active members of a given trip
    @GetMapping("/{tripId}/members/active")
    public ResponseEntity<List<TripMemberDTO>> getActiveTripMembers(@PathVariable("tripId") Long tripId) {
        List<TripMemberDTO> activeMembers = service.getActiveTripMembers(tripId);
        return ResponseEntity.ok(activeMembers);
    }

    // Add new members to trip
    @PostMapping("/{tripId}/add/members")
    public ResponseEntity<Void> addMembers(@PathVariable("tripId") Long tripId, @RequestBody TripMemberRequest request) {
        service.addMember(tripId, request.getEmails());
        return ResponseEntity.noContent().build();
    }

    // Allow member to leave a trip
    @DeleteMapping("/{tripId}/{userId}/delete/member")
    public ResponseEntity<Void> removeMember(@PathVariable("tripId") Long tripId, @PathVariable("userId") Long userId) {
        service.removeMember(userId, tripId);
        return ResponseEntity.noContent().build();
    }

    // Endpoint to get all itineraries of a trip
    @GetMapping("/{tripId}/itineraries")
    public ResponseEntity<List<ItineraryDTO>> getItineraries(@PathVariable("tripId") Long tripId) {
        List<ItineraryDTO> activities = itineraryService.getItineraries(tripId);
        return ResponseEntity.ok(activities);
    }

    // Endpoint to add a new itinerary and automatically create a calendar event
    @PostMapping("/{tripId}/itineraries")
    public ResponseEntity<ItineraryDTO> addItinerary(
            @PathVariable("tripId") Long tripId,
            @RequestBody ItineraryRequest request) {
        // Save itinerary
        ItineraryDTO saved = itineraryService.addItinerary(tripId, request);
        if (saved != null) {
            // Automatically create matching calendar event
            Trip trip = tripRepository.findById(tripId)
                    .orElseThrow(() -> new RuntimeException("Trip not found"));

            CalendarEvent event = new CalendarEvent();
            event.setTitle(saved.getName());
            event.setStart(saved.getDate());               // LocalDateTime directly
            event.setEndTime(saved.getDate().plusHours(2));    // optional duration
            event.setTrip(trip);
            calendarEventRepository.save(event);
        }
        return ResponseEntity.ok(saved);
    }

    // Endpoint to get all expenses for a trip
    @GetMapping("/{tripId}/expenses")
    public ResponseEntity<List<ExpenseDTO>> getExpenses(@PathVariable("tripId") Long tripId) {
        List<ExpenseDTO> expenses = expenseService.getExpenses(tripId);
        return ResponseEntity.ok(expenses);
    }

    // Endpoint to add a new expense
    @PostMapping("/{tripId}/expenses")
    public ResponseEntity<ExpenseDTO> addExpense(@PathVariable("tripId") Long tripId, @RequestBody ExpenseRequest request) {
        ExpenseDTO saved = expenseService.addExpense(tripId, request);
        return ResponseEntity.ok(saved);
    }

    // Endpoint to update an existing expense
    @PutMapping("/{tripId}/expenses/{expenseId}")
    public ResponseEntity<ExpenseDTO> updateExpense(@PathVariable("tripId") Long tripId,
                                                    @PathVariable("expenseId") Long expenseId,
                                                    @RequestBody ExpenseRequest request) {
        ExpenseDTO updated = expenseService.updateExpense(tripId, expenseId, request);
        return ResponseEntity.ok(updated);
    }

    // Endpoint to delete an expense
    @DeleteMapping("/{tripId}/expenses/{expenseId}")
    public ResponseEntity<Void> deleteExpense(@PathVariable("expenseId") Long expenseId) {
        Expense expense = expenseService.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
        // Delete expense itself
        expenseService.deleteExpense(expenseId);

        return ResponseEntity.noContent().build();
    }

    // Endpoint to get all comments
    @GetMapping("/{tripId}/comments")
    public List<CommentDTO> getCommentsByTripId(@PathVariable("tripId") Long tripId) {
        return commentService.getComments(tripId);
    }

    // Endpoint to add a new comment
    @PostMapping("/{tripId}/{userId}/comments")
    public ResponseEntity<CommentDTO> addComment(
            @PathVariable("tripId") Long tripId,
            @PathVariable("userId") Long userId,
            @RequestBody CommentRequest request) {
        CommentDTO saved = commentService.addComment(tripId, userId, request);
        return ResponseEntity.ok(saved);
    }

    // Endpoint to delete an itinerary and its calendar event
    @DeleteMapping("/{tripId}/itineraries/{itineraryId}")
    public ResponseEntity<Void> deleteItinerary(@PathVariable("tripId") Long tripId, @PathVariable("itineraryId") Long itineraryId) {
        Itinerary itinerary = itineraryService.findById(itineraryId)
                .orElseThrow(() -> new RuntimeException("Itinerary not found"));

        // Delete the matching calendar event (match by title & start)
        List<CalendarEvent> events = calendarEventRepository.findByTripTripId(tripId);
        events.stream()
                .filter(e -> e.getTitle().equals(itinerary.getName())
                        && e.getStart().equals(itinerary.getDate()))
                .forEach(calendarEventRepository::delete);

        // Delete itinerary itself
        itineraryService.deleteItinerary(itineraryId);

        return ResponseEntity.noContent().build();
    }

}
