package au.edu.sydney.elec5619.tripsync.controller;

import java.util.List;

import au.edu.sydney.elec5619.tripsync.service.CommentService;
import au.edu.sydney.elec5619.tripsync.service.ExpenseService;
import au.edu.sydney.elec5619.tripsync.service.ItineraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    //Endpoint to get all trips associated with logged in user
    @GetMapping("/user/{userId}")
    public List<TripDTO> getTripsByUserId(@PathVariable Long userId) {
        return service.getTripsByUserId(userId);
    }

    //Endpoint to create a new trip
    @PostMapping("/create")
    public TripDTO create(@RequestBody TripRequest request) {
        return service.create(request);
    }
    
    // Endpoint to delete a trip
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.remove(id);
        return ResponseEntity.noContent().build();
    }

    //Endpoint to get all members of a given trip
    @GetMapping("/{tripId}/members")
    public ResponseEntity<List<TripMemberDTO>> getTripMembers(@PathVariable Long tripId) {
        List<TripMemberDTO> members = service.getTripMembers(tripId);
        return ResponseEntity.ok(members);
    }

    // Add new members to trip
    @PostMapping("/{tripId}/add/members")
    public ResponseEntity<Void> addMembers(@PathVariable Long tripId, @RequestBody TripMemberRequest request) {
        service.addMember(tripId, request.getEmails());
        return ResponseEntity.noContent().build();
    }

    // Allow member to leave a trip
    @DeleteMapping("/{tripId}/{userId}/delete/member")
    public ResponseEntity<Void> removeMember(@PathVariable Long tripId, @PathVariable Long userId) {
        service.removeMember(userId, tripId);
        return ResponseEntity.noContent().build();
    }

    //Endpoint to get all itineraries of a trip
    @GetMapping("/{tripId}/itineraries")
    public ResponseEntity<List<ItineraryDTO>> getItineraries(@PathVariable Long tripId) {
        List<ItineraryDTO> activities = itineraryService.getItineraries(tripId);
        return ResponseEntity.ok(activities);
    }

    //Endpoint to add a new itinerary
    @PostMapping("/{tripId}/itineraries")
    public ResponseEntity<ItineraryDTO> addItinerary(
            @PathVariable Long tripId,
            @RequestBody ItineraryRequest request) {
        ItineraryDTO saved = itineraryService.addItinerary(tripId, request);
        return ResponseEntity.ok(saved);
    }

    //Endpoint to get all expenses for a trip
    @GetMapping("/{tripId}/expenses")
    public ResponseEntity<List<ExpenseDTO>> getExpenses(@PathVariable Long tripId) {
        List<ExpenseDTO> expenses = expenseService.getExpenses(tripId);
        return ResponseEntity.ok(expenses);
    }

    //Endpoint to add a new expense
    @PostMapping("/{tripId}/expenses")
    public ResponseEntity<ExpenseDTO> addExpense(@PathVariable Long tripId, @RequestBody ExpenseRequest request) {
        ExpenseDTO saved = expenseService.addExpense(tripId, request);
        return ResponseEntity.ok(saved);
    }

    //Endpoint to get all comments
    @GetMapping("/{tripId}/comments")
    public List<CommentDTO> getCommentsByTripId(@PathVariable Long tripId) {
        return commentService.getComments(tripId);
    }

    //Endpoint to add a new comment
    @PostMapping("/{tripId}/{userId}/comments")
    public ResponseEntity<CommentDTO> addComment(
            @PathVariable Long tripId,
            @PathVariable Long userId,
            @RequestBody CommentRequest request) {
        CommentDTO saved = commentService.addComment(tripId, userId, request);
        return ResponseEntity.ok(saved);
    }
}
