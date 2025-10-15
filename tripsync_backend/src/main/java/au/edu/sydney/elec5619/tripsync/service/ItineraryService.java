package au.edu.sydney.elec5619.tripsync.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import au.edu.sydney.elec5619.tripsync.model.Itinerary;
import au.edu.sydney.elec5619.tripsync.repository.ItineraryRepository;
import au.edu.sydney.elec5619.tripsync.DTO.ItineraryDTO;
import au.edu.sydney.elec5619.tripsync.DTO.ItineraryRequest;
import au.edu.sydney.elec5619.tripsync.model.Trip;
import au.edu.sydney.elec5619.tripsync.repository.TripRepository;

@Service
public class ItineraryService {

    @Autowired
    private ItineraryRepository itineraryRepository;

    @Autowired
    private TripRepository tripRepository;

    /**
     * Retrieve all itineraries for a specific trip.
     */
    public List<ItineraryDTO> getItineraries(Long tripId) {
        return itineraryRepository.findByTripTripId(tripId)
                .stream()
                .map(it -> new ItineraryDTO(
                        it.getItineraryId(),
                        it.getName(),
                        it.getDate()
                ))
                .collect(Collectors.toList());
    }

    /**
     * Add a new itinerary to a trip.
     */
    @Transactional
    public ItineraryDTO addItinerary(Long tripId, ItineraryRequest request) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        Itinerary itinerary = new Itinerary();
        itinerary.setTrip(trip);
        itinerary.setName(request.getName());
        itinerary.setDate(request.getDate());

        Itinerary saved = itineraryRepository.save(itinerary);

        return new ItineraryDTO(saved.getItineraryId(), saved.getName(), saved.getDate());
    }

    /**
     * Find an itinerary by its ID.
     */
    public Optional<Itinerary> findById(Long itineraryId) {
        return itineraryRepository.findById(itineraryId);
    }

    /**
     * Delete an itinerary by ID.
     */
    @Transactional
    public void deleteItinerary(Long itineraryId) {
        itineraryRepository.deleteById(itineraryId);
    }
}
