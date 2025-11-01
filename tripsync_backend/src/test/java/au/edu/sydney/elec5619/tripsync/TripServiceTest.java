package au.edu.sydney.elec5619.tripsync;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import au.edu.sydney.elec5619.tripsync.DTO.TripDTO;
import au.edu.sydney.elec5619.tripsync.DTO.TripMemberDTO;
import au.edu.sydney.elec5619.tripsync.DTO.TripRequest;
import au.edu.sydney.elec5619.tripsync.model.Trip;
import au.edu.sydney.elec5619.tripsync.model.TripMember;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.repository.TripMemberRepository;
import au.edu.sydney.elec5619.tripsync.repository.TripRepository;
import au.edu.sydney.elec5619.tripsync.repository.UserRepository;
import au.edu.sydney.elec5619.tripsync.service.TripService;

@ExtendWith(MockitoExtension.class)
class TripServiceTest {

    @Mock
    private TripRepository tripRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TripMemberRepository tripMemberRepository;

    @InjectMocks
    private TripService tripService;

    private static User user(long id) {
        User u = new User();
        u.setUserId(id);
        return u;
    }

    private static Trip trip(long id, String title, String image, long ownerId, LocalDate date) {
        Trip t = new Trip();
        t.setTripId(id);
        t.setTitle(title);
        t.setImageUrl(image);
        t.setUser(user(ownerId));
        t.setDate(date);
        return t;
    }

    private static TripMember tripMember(long id, String role, User user, Trip trip, LocalDateTime date, boolean isActive) {
        TripMember t = new TripMember();
        t.setRoleId(id);
        t.setRole(role);
        t.setUser(user);
        t.setTrip(trip);
        t.setTimestamp(date);
        t.setActive(isActive);
        return t;
    }

    // ======= FETCH TRIPS =======
    // Get all trips from both admin and editor and return without duplications
    @Test
    void getTripsForUser_AdminAndEditor_noDuplicate() {
        Long userId = 7L;
        Trip adminTrip = trip(1L, "My Trip", "img1.jpg", userId, LocalDate.now());
        TripMember duplicateInMemberList = tripMember(
            12L,
            "Editor", 
            user(userId), 
            trip(1L, 
                "My Trip", 
                "img1.jpg", 
                userId, 
                LocalDate.now()), 
            LocalDateTime.now(),
            true);

        when(tripRepository.findByUserUserId(userId)).thenReturn(List.of(adminTrip));
        when(tripMemberRepository.findByUserUserId(userId)).thenReturn(List.of(duplicateInMemberList));

        List<TripDTO> result = tripService.getTripsByUserId(userId);

        // Only one trip must return
        assertThat(result).hasSize(1);
        // The role stays admin
        assertThat(result.get(0).getRole()).isEqualTo("admin");
    }

    // Return empty array on no trips
    @Test
    void getTripsForUser_andReturnsEmptyWhenNoTrips() {
        Long userId = 77L;
        when(tripRepository.findByUserUserId(userId)).thenReturn(List.of());
        when(tripMemberRepository.findByUserUserId(userId)).thenReturn(List.of());

        List<TripDTO> result = tripService.getTripsByUserId(userId);

        assertThat(result).isEmpty();
        verify(tripRepository).findByUserUserId(userId);
        verify(tripMemberRepository).findByUserUserId(userId);
        verifyNoMoreInteractions(tripRepository);
    }

    // Return only admin trips if there is no trips from editors
    @Test
    void returnsAdminOnly_whenEditorIsEmpty() {
        long userId = 43L;
        var adminTrips = List.of(trip(7L, "My Trip", "img1.jpg", userId, LocalDate.now()));

        when(tripRepository.findByUserUserId(userId)).thenReturn(new ArrayList<>(adminTrips));
        when(tripMemberRepository.findByUserUserId(userId)).thenReturn(new ArrayList<>());

        var out = tripService.getTripsByUserId(userId);

        assertEquals(1, out.size());
        assertEquals(7L, out.get(0).getTripId());
    }

    // ======= ADD TRIPS =======

    // Create a new trip and return data
    @Test
    void createTrip_andReturnsDtoWithAdminRole() {

        TripRequest request = new TripRequest(
            "Blue Mountains", 
            "blue.jpg", 
            43L, 
            LocalDate.of(2025, 10, 20));

        User owner = user(request.getUserId());

        // Owner exists
        when(userRepository.findById(request.getUserId())).thenReturn(Optional.of(owner));

        // Save Trip in database
        when(tripRepository.save(any(Trip.class))).thenAnswer(inv -> {
            Trip t = inv.getArgument(0, Trip.class);
            t.setTripId(1001L);
            return t;
        });

        // Save TripMember and return persisted object (id not required for test)
        when(tripMemberRepository.save(any(TripMember.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        TripDTO dto = tripService.create(request);

        // Assert DTO
        assertThat(dto).isNotNull();
        assertThat(dto.getTripId()).isEqualTo(1001L);
        assertThat(dto.getTitle()).isEqualTo(request.getTitle());
        assertThat(dto.getImageUrl()).isEqualTo(request.getImageUrl());
        assertThat(dto.getUserId()).isEqualTo(request.getUserId());
        assertThat(dto.getDate()).isEqualTo(request.getDate());
        assertThat(dto.getRole()).isEqualTo("admin");

        // Verify persistence order: Trip saved before TripMember
        InOrder inOrder = inOrder(tripRepository, tripMemberRepository);
        inOrder.verify(tripRepository).save(any(Trip.class));
        inOrder.verify(tripMemberRepository).save(any(TripMember.class));

        // Capture saved entities to inspect field values
        ArgumentCaptor<Trip> tripCap = ArgumentCaptor.forClass(Trip.class);
        verify(tripRepository, times(1)).save(tripCap.capture());
        Trip savedTrip = tripCap.getValue();
        assertThat(savedTrip.getTitle()).isEqualTo(request.getTitle());
        assertThat(savedTrip.getImageUrl()).isEqualTo(request.getImageUrl());
        assertThat(savedTrip.getDate()).isEqualTo(request.getDate());
        assertThat(savedTrip.getUser()).isSameAs(owner);

        ArgumentCaptor<TripMember> memberCap = ArgumentCaptor.forClass(TripMember.class);
        verify(tripMemberRepository, times(1)).save(memberCap.capture());
        TripMember savedMember = memberCap.getValue();
        assertThat(savedMember.getUser()).isSameAs(owner);
        assertThat(savedMember.getTrip()).isSameAs(savedTrip);
        assertThat(savedMember.getRole()).isIn("ADMIN", "admin");

        verify(userRepository, times(1)).findById(request.getUserId());
        verifyNoMoreInteractions(tripRepository, tripMemberRepository, userRepository);
    }

    // Runtime error must be thrown when there is no user id
    @Test
    void createTrip_userNotFound_throwsRuntimeException() {
        long userId = 99L;
        TripRequest request = new TripRequest(
            "Blue Mountains", 
            "blue.jpg", 
            43L, 
            LocalDate.of(2025, 10, 20));

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> tripService.create(request));

        verify(tripRepository, never()).save(any());
        verify(tripMemberRepository, never()).save(any());
    }

    // ======= DELETE TRIP =======

    // Delete a trip
    @Test
    void deleteTrip_byId() {
        long tripId = 7L;
        // service checks existence first
        when(tripRepository.existsById(tripId)).thenReturn(true);

        tripService.remove(tripId);

        // verify calls
        verify(tripRepository).existsById(tripId);
        verify(tripRepository).deleteById(tripId);
    }

    // Throw runtime error on no trip
    @Test
    void deleteTrip_tripNotFound_throwsException() {
        long tripId = 999L;

        // Mock repo to return empty
        when(tripRepository.existsById(tripId)).thenReturn(false);

        // Assert exception
        assertThrows(RuntimeException.class, () -> tripService.remove(tripId));

        // Delete should not be called
        verify(tripRepository, never()).delete(any());
    }

    // ======= GET TRIP MEMBERS =======

    // Get all trip members for a specific trip
    @Test
    void getMembersByTripId_ReturnsNoneEmptyList() {
        Long tripId = 1001L;

        // Mock returned TripMember objects
        TripMember m1 = tripMember(
            1L, 
            "admin", 
            user(43L), 
            trip(1L, 
                "My Trip", 
                "img1.jpg", 
                43L, 
                LocalDate.now()),
            LocalDateTime.now(),
            true);
        TripMember m2 = tripMember(
            2L, 
            "editor", 
            user(48L), 
            trip(1L, 
                "My Trip", 
                "img1.jpg", 
                48L, 
                LocalDate.now()),
            LocalDateTime.now(),
            true);

        when(tripMemberRepository.findByTripTripId(tripId))
                .thenReturn(List.of(m1, m2)); // adjust method name to your repo

        List<TripMemberDTO> result = tripService.getTripMembers(tripId);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getUserId()).isEqualTo(43L);
        assertThat(result.get(0).getRole()).isEqualTo("admin");
        assertThat(result.get(1).getUserId()).isEqualTo(48L);
        assertThat(result.get(1).getRole()).isEqualTo("editor");

        verify(tripMemberRepository, times(1)).findByTripTripId(tripId);
    }

    // Return empty list on no member
    @Test
    void getMembersByTrip_returnsEmptyList() {
        long tripId = 99L;
        when(tripMemberRepository.findByTripTripId(tripId)).thenReturn(List.of());

        List<TripMemberDTO> out = tripService.getTripMembers(tripId);

        assertNotNull(out);
        assertTrue(out.isEmpty());
        verify(tripMemberRepository).findByTripTripId(tripId);
    }

    // ======= TRIP MEMBER MANAGEMENT =======
    @Test
    void getActiveTripMembers_returnsList() {
        Long tripId = 1L;

        Trip t = trip(1L, "Trip1", "img1", 10L, LocalDate.now());
        User u = user(10L);
        TripMember m = tripMember(100L, "editor", u, t, LocalDateTime.now(), true);

        when(tripMemberRepository.findByTripTripIdAndIsActiveTrue(tripId))
                .thenReturn(List.of(m));

        List<TripMemberDTO> result = tripService.getActiveTripMembers(tripId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUserId()).isEqualTo(10L);
        assertThat(result.get(0).isActive()).isTrue();
    }

    @Test
    void getActiveTripMembers_emptyList() {
        Long tripId = 99L;
        when(tripMemberRepository.findByTripTripIdAndIsActiveTrue(tripId))
                .thenReturn(List.of());

        List<TripMemberDTO> result = tripService.getActiveTripMembers(tripId);

        assertThat(result).isEmpty();
        verify(tripMemberRepository).findByTripTripIdAndIsActiveTrue(tripId);
    }

    @Test
    void addMember_success_newMember() {
        Long tripId = 1L;
        Trip t = trip(tripId, "Trip1", "img1", 10L, LocalDate.now());
        User u = user(10L);
        List<String> emails = List.of("alice@example.com");

        when(tripRepository.findById(tripId)).thenReturn(Optional.of(t));
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(u));
        when(tripMemberRepository.findByUser_UserIdAndTrip_TripId(10L, tripId))
                .thenReturn(Optional.empty());
        when(tripMemberRepository.save(any(TripMember.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        tripService.addMember(tripId, emails);

        verify(tripMemberRepository).save(any(TripMember.class));
    }

    @Test
    void addMember_existingInactive_reactivates() {
        Long tripId = 1L;
        Trip t = trip(tripId, "Trip1", "img1", 10L, LocalDate.now());
        User u = user(10L);
        TripMember m = tripMember(100L, "editor", u, t, LocalDateTime.now(), false); // inactive
        List<String> emails = List.of("alice@example.com");

        when(tripRepository.findById(tripId)).thenReturn(Optional.of(t));
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(u));
        when(tripMemberRepository.findByUser_UserIdAndTrip_TripId(10L, tripId))
                .thenReturn(Optional.of(m));
        when(tripMemberRepository.save(m)).thenReturn(m);

        tripService.addMember(tripId, emails);

        assertThat(m.isActive()).isTrue();
        verify(tripMemberRepository).save(m);
    }

    @Test
    void addMember_noEmails_throws() {
        Long tripId = 1L;
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                tripService.addMember(tripId, List.of()));
        assertThat(ex.getMessage()).isEqualTo("No emails received");
    }

    @Test
    void addMember_tripNotFound_throws() {
        Long tripId = 1L;
        List<String> emails = List.of("alice@example.com");
        when(tripRepository.findById(tripId)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                tripService.addMember(tripId, emails));
        assertThat(ex.getMessage()).isEqualTo("Trip not found");
    }

    @Test
    void addMember_emailNotFound_skips() {
        Long tripId = 1L;
        Trip t = trip(tripId, "Trip1", "img1", 10L, LocalDate.now());
        List<String> emails = List.of("bob@example.com");

        when(tripRepository.findById(tripId)).thenReturn(Optional.of(t));
        when(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.empty());

        tripService.addMember(tripId, emails);

        verify(tripMemberRepository, never()).save(any());
    }

    @Test
    void removeMember_success() {
        Long tripId = 1L;
        User u = user(10L);
        Trip t = trip(tripId, "Trip1", "img1", 10L, LocalDate.now());
        TripMember m = tripMember(100L, "editor", u, t, LocalDateTime.now(), true);

        when(tripMemberRepository.findByUser_UserIdAndTrip_TripId(10L, tripId))
                .thenReturn(Optional.of(m));
        when(tripMemberRepository.save(m)).thenReturn(m);

        tripService.removeMember(10L, tripId);

        assertThat(m.isActive()).isFalse();
        verify(tripMemberRepository).save(m);
    }

    @Test
    void removeMember_notFound_throws() {
        Long tripId = 1L;
        when(tripMemberRepository.findByUser_UserIdAndTrip_TripId(10L, tripId))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                tripService.removeMember(10L, tripId));

        assertThat(ex.getMessage()).isEqualTo("No member found");
    }
}