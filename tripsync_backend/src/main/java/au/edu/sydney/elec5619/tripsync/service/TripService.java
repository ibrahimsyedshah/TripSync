package au.edu.sydney.elec5619.tripsync.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import au.edu.sydney.elec5619.tripsync.DTO.TripDTO;
import au.edu.sydney.elec5619.tripsync.DTO.TripRequest;
import au.edu.sydney.elec5619.tripsync.model.Trip;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.repository.TripRepository;
import au.edu.sydney.elec5619.tripsync.repository.UserRepository;

@Service
public class TripService {

    @Autowired
    private TripRepository repository;

    @Autowired 
    private UserRepository userRepository;

    // Get all saved trips
    public List<TripDTO> getAll() {
        return repository.findAll()
        .stream()
        .map(trip -> new TripDTO(
            trip.getTripId(), 
            trip.getTitle(), 
            trip.getImageUrl(),
            trip.getUser().getUserId()))
        .collect(Collectors.toList());
    }

    // Create a new trip
    public TripDTO create(TripRequest request) {
        User user = userRepository.findById(request.getUserId())
        .orElseThrow(() -> new RuntimeException("User not found"));

        Trip trip = new Trip();
        trip.setTitle(request.getTitle());
        trip.setImageUrl(request.getImageUrl());
        trip.setUser(user);

        Trip savedTrip = repository.save(trip);
        return new TripDTO(
            savedTrip.getTripId(), 
            savedTrip.getTitle(), 
            savedTrip.getImageUrl(),
            savedTrip.getUser().getUserId());
    }

    // Delete a trip
    public void remove(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("This trip does not exists.");
        }
        repository.deleteById(id);
    }
    
}
