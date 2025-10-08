package au.edu.sydney.elec5619.tripsync.controller;

import java.util.List;

import au.edu.sydney.elec5619.tripsync.model.TripMember;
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
import au.edu.sydney.elec5619.tripsync.DTO.TripRequest;
import au.edu.sydney.elec5619.tripsync.DTO.ItineraryDTO;
import au.edu.sydney.elec5619.tripsync.DTO.ItineraryRequest;
import au.edu.sydney.elec5619.tripsync.service.TripService;
import au.edu.sydney.elec5619.tripsync.service.ItineraryService;

@RestController
@RequestMapping("/api/trip")
@CrossOrigin(origins = "http://localhost:3000") 
public class TripController {

    @Autowired
    private TripService service;

    @Autowired
    private ItineraryService itineraryService;

//    //Endpoint to get all trips
//    @GetMapping
//    public List<TripDTO> getAll() {
//        return service.getAll();
//    }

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

    //Endpoint to get all itineraries of a given trip
    @GetMapping("/{tripId}/itineraries")
    public ResponseEntity<List<ItineraryDTO>> getItineraries(@PathVariable Long tripId) {
        List<ItineraryDTO> activities = itineraryService.getItineraries(tripId);
        return ResponseEntity.ok(activities);
    }

    //Endpoint to add a new itinerary to a trip
    @PostMapping("/{tripId}/itineraries")
    public ResponseEntity<ItineraryDTO> addItinerary(
            @PathVariable Long tripId,
            @RequestBody ItineraryRequest request) {
        ItineraryDTO saved = itineraryService.addItinerary(tripId, request);
        return ResponseEntity.ok(saved);
    }
}
