package au.edu.sydney.elec5619.tripsync.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import au.edu.sydney.elec5619.tripsync.DTO.TripDTO;
import au.edu.sydney.elec5619.tripsync.DTO.TripRequest;
import au.edu.sydney.elec5619.tripsync.DTO.TripMemberDTO;
import au.edu.sydney.elec5619.tripsync.model.Trip;
import au.edu.sydney.elec5619.tripsync.model.TripMember;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.repository.TripMemberRepository;
import au.edu.sydney.elec5619.tripsync.repository.TripRepository;
import au.edu.sydney.elec5619.tripsync.repository.UserRepository;
import jakarta.transaction.Transactional;

@Service
public class TripService {

    @Autowired
    private TripRepository tripRepository;

    @Autowired 
    private UserRepository userRepository;

    @Autowired
    private TripMemberRepository tripMemberRepository;

//    // Get all saved trips
//    public List<TripDTO> getAll() {
//        return tripRepository.findAll()
//        .stream()
//        .map(trip -> new TripDTO(
//            trip.getTripId(),
//            trip.getTitle(),
//            trip.getImageUrl(),
//            trip.getUser().getUserId(),
//            trip.getDate()))
//        .collect(Collectors.toList());
//    }

    // Get trips asscociated with user
    public List<TripDTO> getTripsByUserId(Long userId) {
        List<TripDTO> associatedTrips = tripRepository.findByUserUserId(userId)
                .stream()
                .map(trip -> new TripDTO(
                        trip.getTripId(),
                        trip.getTitle(),
                        trip.getImageUrl(),
                        trip.getUser().getUserId(),
                        trip.getDate(),
                        "admin"))
                .collect(Collectors.toList());

        List<TripDTO> memberTrips = tripMemberRepository.findByUserUserId(userId)
                .stream()
                .map(TripMember::getTrip)
                .filter(trip -> !trip.getUser().getUserId().equals(userId))
                .map(trip -> new TripDTO(
                        trip.getTripId(),
                        trip.getTitle(),
                        trip.getImageUrl(),
                        trip.getUser().getUserId(),
                        trip.getDate(),
                        "editor")) // mark as editor
                .collect(Collectors.toList());

        associatedTrips.addAll(memberTrips);
        return associatedTrips;
    }

    // Create a new trip
    @Transactional
    public TripDTO create(TripRequest request) {
        User user = userRepository.findById(request.getUserId())
        .orElseThrow(() -> new RuntimeException("User not found"));
        String role = "admin";

        Trip trip = new Trip();
        trip.setTitle(request.getTitle());
        trip.setImageUrl(request.getImageUrl());
        trip.setUser(user);
        trip.setDate(request.getDate());
        Trip savedTrip = tripRepository.save(trip);

        TripMember member = new TripMember();
        member.setRole(role);
        member.setUser(user);
        member.setTrip(savedTrip);
        tripMemberRepository.save(member);

        return new TripDTO(
            savedTrip.getTripId(), 
            savedTrip.getTitle(), 
            savedTrip.getImageUrl(),
            savedTrip.getUser().getUserId(),
            savedTrip.getDate(), role);
    }

    // Delete a trip
    public void remove(Long id) {
        if (!tripRepository.existsById(id)) {
            throw new RuntimeException("This trip does not exists.");
        }
        tripRepository.deleteById(id);
    }

    // Get all members from a trip
    public List<TripMemberDTO> getTripMembers(Long tripId) {
        return tripMemberRepository.findByTripTripId(tripId)
                .stream()
                .map(member -> new TripMemberDTO(
                        member.getRoleId(),
                        member.getRole(),
                        member.getUser().getUserId(),
                        member.getUser().getUsername()
                ))
                .collect(Collectors.toList());
    }
    
}
