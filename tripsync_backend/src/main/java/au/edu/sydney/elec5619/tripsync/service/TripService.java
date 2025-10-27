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
                .filter(TripMember::isActive)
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
        member.setActive(true);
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
                        member.getUser().getUsername(),
                        member.isActive()
                ))
                .collect(Collectors.toList());
    }

    // Get all active members from a trip
    public List<TripMemberDTO> getActiveTripMembers(Long tripId) {
        return tripMemberRepository.findByTripTripIdAndIsActiveTrue(tripId)
                .stream()
                .map(member -> new TripMemberDTO(
                        member.getRoleId(),
                        member.getRole(),
                        member.getUser().getUserId(),
                        member.getUser().getUsername(),
                        member.isActive()
                ))
                .collect(Collectors.toList());
    }

    // Add member to a trip
    @Transactional
    public void addMember(Long tripId, List<String> emails) {
        if (emails.size() <= 0 && emails.isEmpty()) {
            throw new RuntimeException("No emails received");
        }

        Trip trip = tripRepository.findById(tripId).orElseThrow(() -> new RuntimeException("Trip not found"));
        
        for (String email: emails) {
            User user = userRepository.findByEmail(email).orElse(null);

            if (user == null) continue;

            TripMember existingMember = tripMemberRepository.findByUser_UserIdAndTrip_TripId(user.getUserId(), tripId).orElse(null);
            if (existingMember != null) {
                // Reactivate member if previously inactive
                if (!existingMember.isActive()) {
                    existingMember.setActive(true);
                    tripMemberRepository.save(existingMember);
                }
            } else {
                // Add new member
                TripMember newMember = new TripMember();
                newMember.setRole("editor");
                newMember.setUser(user);
                newMember.setTrip(trip);
                newMember.setActive(true);
                tripMemberRepository.save(newMember);
            }
        }
    }

    // Allow member to leave a trip
    public void removeMember(Long userId, Long tripId) {
        TripMember member = tripMemberRepository.findByUser_UserIdAndTrip_TripId(userId, tripId)
        .orElseThrow(() -> new RuntimeException("No member found"));
        member.setActive(false);
        tripMemberRepository.save(member);
    }
}
