package au.edu.sydney.elec5619.tripsync;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.*;

import au.edu.sydney.elec5619.tripsync.DTO.ItineraryDTO;
import au.edu.sydney.elec5619.tripsync.DTO.ItineraryRequest;
import au.edu.sydney.elec5619.tripsync.model.Itinerary;
import au.edu.sydney.elec5619.tripsync.model.Trip;
import au.edu.sydney.elec5619.tripsync.repository.ItineraryRepository;
import au.edu.sydney.elec5619.tripsync.repository.TripRepository;
import au.edu.sydney.elec5619.tripsync.service.ItineraryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

class ItineraryServiceTest {

    @InjectMocks
    private ItineraryService itineraryService;

    @Mock
    private ItineraryRepository itineraryRepository;

    @Mock
    private TripRepository tripRepository;

    private Trip trip;
    private Itinerary itinerary;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        trip = new Trip();
        trip.setTripId(1L);

        itinerary = new Itinerary();
        itinerary.setItineraryId(100L);
        itinerary.setName("Visit Museum");
        itinerary.setDate(LocalDateTime.of(2025, 10, 25, 14, 30)); // Use LocalDateTime
        itinerary.setTrip(trip);
    }

    // -------------------------
    // getItineraries
    // -------------------------
    @Test
    void getItineraries_returnsList() {
        when(itineraryRepository.findByTripTripId(1L)).thenReturn(List.of(itinerary));

        List<ItineraryDTO> result = itineraryService.getItineraries(1L);

        assertEquals(1, result.size());
        assertEquals("Visit Museum", result.get(0).getName());
        assertEquals(LocalDateTime.of(2025, 10, 25, 14, 30), result.get(0).getDate());
    }

    @Test
    void getItineraries_emptyList() {
        when(itineraryRepository.findByTripTripId(1L)).thenReturn(Collections.emptyList());

        List<ItineraryDTO> result = itineraryService.getItineraries(1L);

        assertTrue(result.isEmpty());
    }

    // -------------------------
    // addItinerary
    // -------------------------
    @Test
    void addItinerary_success() {
        ItineraryRequest request = new ItineraryRequest();
        request.setName("City Tour");
        request.setDate(LocalDateTime.of(2025, 11, 1, 10, 0)); // LocalDateTime

        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(itineraryRepository.save(any(Itinerary.class))).thenAnswer(inv -> {
            Itinerary it = inv.getArgument(0);
            it.setItineraryId(101L);
            return it;
        });

        var dto = itineraryService.addItinerary(1L, request);

        assertNotNull(dto);
        assertEquals(101L, dto.getItineraryId());
        assertEquals("City Tour", dto.getName());
        assertEquals(LocalDateTime.of(2025, 11, 1, 10, 0), dto.getDate());
    }

    @Test
    void addItinerary_tripNotFound_throws() {
        ItineraryRequest request = new ItineraryRequest();
        request.setName("City Tour");
        request.setDate(LocalDateTime.of(2025, 11, 1, 10, 0));

        when(tripRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                itineraryService.addItinerary(1L, request));

        assertEquals("Trip not found", ex.getMessage());
    }

    // -------------------------
    // findById
    // -------------------------
    @Test
    void findById_exists() {
        when(itineraryRepository.findById(100L)).thenReturn(Optional.of(itinerary));

        Optional<Itinerary> result = itineraryService.findById(100L);

        assertTrue(result.isPresent());
        assertEquals("Visit Museum", result.get().getName());
    }

    @Test
    void findById_notExists() {
        when(itineraryRepository.findById(200L)).thenReturn(Optional.empty());

        Optional<Itinerary> result = itineraryService.findById(200L);

        assertFalse(result.isPresent());
    }

    // -------------------------
    // deleteItinerary
    // -------------------------
    @Test
    void deleteItinerary_callsRepository() {
        itineraryService.deleteItinerary(100L);

        verify(itineraryRepository, times(1)).deleteById(100L);
    }
}
