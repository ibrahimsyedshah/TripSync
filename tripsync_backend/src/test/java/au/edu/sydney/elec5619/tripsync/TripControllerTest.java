package au.edu.sydney.elec5619.tripsync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import au.edu.sydney.elec5619.tripsync.DTO.*;
import au.edu.sydney.elec5619.tripsync.model.CalendarEvent;
import au.edu.sydney.elec5619.tripsync.model.Expense;
import au.edu.sydney.elec5619.tripsync.model.Itinerary;
import au.edu.sydney.elec5619.tripsync.model.Trip;
import au.edu.sydney.elec5619.tripsync.repository.CalendarEventRepository;
import au.edu.sydney.elec5619.tripsync.repository.TripRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import au.edu.sydney.elec5619.tripsync.controller.TripController;
import au.edu.sydney.elec5619.tripsync.service.CommentService;
import au.edu.sydney.elec5619.tripsync.service.ExpenseService;
import au.edu.sydney.elec5619.tripsync.service.ItineraryService;
import au.edu.sydney.elec5619.tripsync.service.TripService;

@ExtendWith(MockitoExtension.class)
public class TripControllerTest {

    @Mock private TripService tripService;

    @Mock private ItineraryService itineraryService;

    @Mock private ExpenseService expenseService;

    @Mock private CommentService commentService;

    @Mock private TripRepository tripRepository;
    @Mock private CalendarEventRepository calendarEventRepository;

    @InjectMocks
    private TripController tripController; 
    
    private TripDTO dto(long tripId, String title, String imageUrl, long userId, LocalDate date, String role) {
        return new TripDTO(tripId, title, imageUrl, userId, date, role);
    }

    private TripRequest req(String title, String img, Long userId, LocalDate date) {
        return new TripRequest(title, img, userId, date);
    }

    private TripMemberDTO member(long roleId, String role, long userId, String username, boolean isActive) {
        return new TripMemberDTO(roleId, role, userId, username, isActive);
    }

    private ItineraryDTO itinerary(long id, String name, LocalDateTime date) {
        return new ItineraryDTO(id, name, date);
    }

    private ExpenseDTO expense(Long id, String name, Double amount, Long paidById, List<ExpenseSplitDTO> expenseSplits) {
        return new ExpenseDTO(id, name, amount, paidById, expenseSplits);
    }

    private ItineraryRequest itineraryRequest(String name, LocalDateTime date) {
        ItineraryRequest r = new ItineraryRequest();
        r.setName(name);
        r.setDate(date);
        return r;
    }

    private ExpenseRequest expenseRequest(String name, Double amount) {
        ExpenseRequest req = new ExpenseRequest();
        req.setName(name);
        req.setAmount(amount);
        return req;
    }

    private CommentRequest commentRequest(String content) {
        CommentRequest request = new CommentRequest(content);
        request.setContent(content);
        return request;
    }

    private CommentDTO comment(Long commentId, String username, String content, LocalDateTime timestamp) {
        return new CommentDTO(commentId, username, content, LocalDateTime.now());
    }

    // ======= Trips =======
    
    // Fetch trips
    @Test
    void getTrips_returnsServiceResult() {
        long userId = 43L;
        var d1 = dto(11L, "Sydney", "http://img/11.jpg", userId, LocalDate.of(2025, 6, 1), "ADMIN");
        var d2 = dto(12L, "Melbourne", "http://img/12.jpg", userId, LocalDate.of(2025, 6, 2), "EDITOR");

        when(tripService.getTripsByUserId(userId)).thenReturn(List.of(d1, d2));

        var out = tripController.getTripsByUserId(userId);

        assertEquals(2, out.size());
        assertEquals(11L, out.get(0).getTripId());
        assertEquals(12L, out.get(1).getTripId());
        verify(tripService).getTripsByUserId(userId);
    }

    // Return empty trip list
    @Test
    void getTrips_emptyList() {
        long userId = 77L;
        when(tripService.getTripsByUserId(userId)).thenReturn(List.of());

        var out = tripController.getTripsByUserId(userId);

        assertEquals(0, out.size());
        verify(tripService).getTripsByUserId(userId);
    } 

    // Create trips
    @Test
    void createTrip_returnsServiceResult() {
        var request  = req("Sydney", "http://img/11.jpg", 43L, LocalDate.of(2025,6,1));
        var expected = dto(11L, "Sydney", "http://img/11.jpg", 43L, LocalDate.of(2025,6,1), "ADMIN");

        when(tripService.create(request)).thenReturn(expected);

        var out = tripController.create(request);

        assertNotNull(out);
        assertEquals(11L, out.getTripId());
        assertEquals("Sydney", out.getTitle());
        assertEquals("http://img/11.jpg", out.getImageUrl());
        assertEquals(43L, out.getUserId());
        assertEquals(LocalDate.of(2025,6,1), out.getDate());
        assertEquals("ADMIN", out.getRole());

        // verify the controller forwarded the SAME request object
        ArgumentCaptor<TripRequest> cap = ArgumentCaptor.forClass(TripRequest.class);
        verify(tripService).create(cap.capture());
        assertSame(request, cap.getValue());
    }

    // Return null on no data
    @Test
    void createTrip_serviceReturnsNull() {
        var request = req("X", null, 1L, LocalDate.of(2025,1,1));
        when(tripService.create(request)).thenReturn(null);

        var out = tripController.create(request);

        assertNull(out);
        verify(tripService).create(request);
    }

    // Delete trip with success
    @Test
    void deleteTrip_success_returns204() {
        long tripId = 10L;

        ResponseEntity<Void> response = tripController.delete(tripId);

        verify(tripService).remove(tripId);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    // Delete trip with runtime error
    @Test
    void deleteTrip_returnsRuntimeException() {
        long tripId = 99L;
        doThrow(new RuntimeException("Trip not found")).when(tripService).remove(tripId);

        assertThrows(RuntimeException.class, () -> tripController.delete(tripId));
        verify(tripService).remove(tripId);
    }

    // Get trip members
    @Test
    void getMembers_returns200AndList() {
        long tripId = 1L;
        var m1 = member(1L, "ADMIN", 10L, "alice", true);
        var m2 = member(2L, "EDITOR", 11L, "bob", true);

        when(tripService.getTripMembers(tripId)).thenReturn(List.of(m1, m2));

        ResponseEntity<List<TripMemberDTO>> resp = tripController.getTripMembers(tripId);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals(2, resp.getBody().size());
        assertEquals(1L, resp.getBody().get(0).getRoleId());
        assertEquals("ADMIN", resp.getBody().get(0).getRole());
        assertEquals(10L, resp.getBody().get(0).getUserId());
        assertEquals("alice", resp.getBody().get(0).getUsername());
        verify(tripService).getTripMembers(tripId);
    }

    // Get trip members returning status ok
    @Test
    void getMembers_empty_returns200AndEmptyList() {
        long tripId = 2L;
        when(tripService.getTripMembers(tripId)).thenReturn(List.of());

        ResponseEntity<List<TripMemberDTO>> resp = tripController.getTripMembers(tripId);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertTrue(resp.getBody().isEmpty());
        verify(tripService).getTripMembers(tripId);
    }

    // ======= ITINERARIES =======

    // Return list of itineraries with status ok
    @Test
    void getItineraries_returnsListStatus200() {
        long tripId = 5L;
        var i1 = itinerary(100L, "Day 1 - Arrival", LocalDateTime.of(2025, 6, 10, 10, 0));
        var i2 = itinerary(101L, "City Tour", LocalDateTime.of(2025, 6, 11, 9, 30));

        when(itineraryService.getItineraries(tripId)).thenReturn(List.of(i1, i2));

        ResponseEntity<List<ItineraryDTO>> response = tripController.getItineraries(tripId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        assertEquals("Day 1 - Arrival", response.getBody().get(0).getName());
        verify(itineraryService).getItineraries(tripId);
    }

    // Return empty itinerary list
    @Test
    void getItineraries_EmptyList() {
        long tripId = 10L;

        when(itineraryService.getItineraries(tripId)).thenReturn(List.of());

        ResponseEntity<List<ItineraryDTO>> response = tripController.getItineraries(tripId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(itineraryService).getItineraries(tripId);
    }

    // Add and return the saved itinerary DTO
    @Test
    void addItinerary_returnsSavedItineraryDTO() {
        long tripId = 100L;
        Trip mockTrip = new Trip();
        mockTrip.setTripId(tripId);
        when(tripRepository.findById(tripId)).thenReturn(Optional.of(mockTrip));
        var request = itineraryRequest("Day 1 - Arrival", LocalDateTime.of(2025, 6, 10, 10, 0));
        var saved = itinerary(500L, "Day 1 - Arrival", LocalDateTime.of(2025, 6, 10, 10, 0));

        when(itineraryService.addItinerary(tripId, request)).thenReturn(saved);

        ResponseEntity<ItineraryDTO> response = tripController.addItinerary(tripId, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(500L, response.getBody().getItineraryId());
        assertEquals("Day 1 - Arrival", response.getBody().getName());
        verify(itineraryService).addItinerary(tripId, request);
    }

    // Add and return null responses
    @Test
    void addItinerary_allowsNullResponse() {
        long tripId = 100L;
        var request = itineraryRequest("Empty", LocalDateTime.now());
        when(itineraryService.addItinerary(tripId, request)).thenReturn(null);

        ResponseEntity<ItineraryDTO> response = tripController.addItinerary(tripId, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(itineraryService).addItinerary(tripId, request);
    }

    @Test
    void addItinerary_tripNotFound_throwsRuntimeException() {
        long tripId = 200L;
        ItineraryRequest request = itineraryRequest("Test", LocalDateTime.now());

        ItineraryDTO dto = new ItineraryDTO(1L, "Test", LocalDateTime.now());
        when(itineraryService.addItinerary(tripId, request)).thenReturn(dto);

        when(tripRepository.findById(tripId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> tripController.addItinerary(tripId, request));
    }

    @Test
    void itineraryRequestDTO() {
        LocalDateTime now = LocalDateTime.now();
        ItineraryRequest itinerary = itineraryRequest("Hiking", now);
        assertEquals("Hiking", itinerary.getName());
        assertEquals(now, itinerary.getDate());
        itinerary.setName("Snorkeling");
        itinerary.setDate(now.plusDays(1));
        assertEquals("Snorkeling", itinerary.getName());
        assertEquals(now.plusDays(1), itinerary.getDate());
    }

    // ======= EXPENSES =======

    // Get list of expenses and return status ok
    @Test
    void getExpenses_returnsListStatus200() {
        long tripId = 1L;
        ExpenseSplitDTO split1 = new ExpenseSplitDTO(101L, 150.0, true);
        ExpenseSplitDTO split2 = new ExpenseSplitDTO(102L, 100.0, true);
        ExpenseSplitDTO split3 = new ExpenseSplitDTO(103L, 60.5, true);
        var e1 = new ExpenseDTO(10L, "Hotel", 250.0, 100L, List.of(split1, split2));
        var e2 = new ExpenseDTO(11L, "Taxi", 60.5, 101L, List.of(split3));

        when(expenseService.getExpenses(tripId)).thenReturn(List.of(e1, e2));

        ResponseEntity<List<ExpenseDTO>> response = tripController.getExpenses(tripId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        assertEquals("Hotel", response.getBody().get(0).getName());
        assertEquals(100L, response.getBody().get(0).getPaidByUserId());
        assertEquals(2, response.getBody().get(0).getExpenseSplits().size());
        assertEquals(150.0, response.getBody().get(0).getExpenseSplits().get(0).getAmount());
        assertEquals(101L, response.getBody().get(1).getPaidByUserId());
        verify(expenseService).getExpenses(tripId);
    }

    // Get expenses and return empty list with status ok
    @Test
    void getExpenses_empty_returnsEmptyListStatus200() {
        long tripId = 2L;
        when(expenseService.getExpenses(tripId)).thenReturn(List.of());

        ResponseEntity<List<ExpenseDTO>> response = tripController.getExpenses(tripId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(expenseService).getExpenses(tripId);
    }

    // Add expense with status ok
    @Test
    void addExpense_returnsSavedDTOWithStatus200() {
        long tripId = 100L;
        ExpenseSplitDTO split1 = new ExpenseSplitDTO(1L, 150.0, true);
        ExpenseSplitDTO split2 = new ExpenseSplitDTO(2L, 100.0, true);
        var request = new ExpenseRequest();
        request.setName("Hotel");
        request.setAmount(250.0);
        request.setPaidByUserId(3L);
        request.setExpenseSplits(List.of(split1, split2));
        var saved   = expense(501L, "Hotel", 250.0, 3L, List.of(split1, split2));

        when(expenseService.addExpense(tripId, request)).thenReturn(saved);

        ResponseEntity<ExpenseDTO> resp = tripController.addExpense(tripId, request);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertNotNull(resp.getBody());
        assertEquals(501L, resp.getBody().getExpenseId());
        assertEquals("Hotel", resp.getBody().getName());
        assertEquals(250.0, resp.getBody().getAmount());
        assertEquals(3L, resp.getBody().getPaidByUserId());
        assertEquals(2, resp.getBody().getExpenseSplits().size());
        verify(expenseService).addExpense(tripId, request);
    }

    // Add expense with service returning null
    @Test
    void addExpense_allowsNullBody() {
        long tripId = 100L;
        var request = expenseRequest("Taxi", 60.5);
        when(expenseService.addExpense(tripId, request)).thenReturn(null);

        ResponseEntity<ExpenseDTO> resp = tripController.addExpense(tripId, request);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertNull(resp.getBody());
        verify(expenseService).addExpense(tripId, request);
    }

    // ExpenseRequest default values are null or empty
    @Test
    void expenseRequest_defaultsAreNullOrEmpty() {
        ExpenseRequest req = new ExpenseRequest();
        assertNull(req.getName());
        assertNull(req.getAmount());
        assertNull(req.getPaidByUserId());
        assertNull(req.getExpenseSplits());
    }

    // ExpenseSplitDTO getters and setters
    @Test
    void expenseSplitDTO() {
        ExpenseSplitDTO split = new ExpenseSplitDTO(10L, 99.9, false);
        assertEquals(10L, split.getUserId());
        assertEquals(99.9, split.getAmount());
        assertEquals(false, split.getIncluded());
        split.setUserId(15L);
        split.setAmount(55.5);
        split.setIncluded(true);
        assertEquals(15L, split.getUserId());
        assertEquals(55.5, split.getAmount());
        assertEquals(true, split.getIncluded());
    }

    // ======= COMMENT =======

    // Get comments with status 200
    @Test
    void getComments_returnsListWithStatus200() {
        long tripId = 10L;
        var c1 = comment(1L, "alice", "Hello", LocalDateTime.now());
        var c2 = comment(2L, "bob", "Nice trip", LocalDateTime.now());

        when(commentService.getComments(tripId)).thenReturn(List.of(c1, c2));

        var out = tripController.getCommentsByTripId(tripId);

        assertEquals(2, out.size());
        assertEquals("alice", out.get(0).getUsername());
        verify(commentService).getComments(tripId);
    }

    // Get empty list of comments
    @Test
    void getComments_emptyList_propagatesEmpty() {
        long tripId = 20L;
        when(commentService.getComments(tripId)).thenReturn(List.of());

        var out = tripController.getCommentsByTripId(tripId);

        assertNotNull(out);
        assertTrue(out.isEmpty());
        verify(commentService).getComments(tripId);
    }

    // Add comment and return the saved comment
    @Test
    void addComment_returnsSavedComment() {
        long tripId = 5L;
        long userId = 43L;
        var request = commentRequest("Hello there");
        var saved = comment(1L, "alice", "Hello there", LocalDateTime.now());

        when(commentService.addComment(tripId, userId, request)).thenReturn(saved);

        ResponseEntity<CommentDTO> response = tripController.addComment(tripId, userId, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1L, response.getBody().getCommentId());
        assertEquals("Hello there", response.getBody().getContent());
        verify(commentService).addComment(tripId, userId, request);
    }

    // ======= MEMBERS MANAGEMENT =======

    @Test
    void getActiveTripMembers_returnsActiveMembers() {
        long tripId = 55L;
        var m1 = member(1L, "ADMIN", 101L, "alice", true);
        var m2 = member(2L, "EDITOR", 102L, "bob", true);

        when(tripService.getActiveTripMembers(tripId)).thenReturn(List.of(m1, m2));

        ResponseEntity<List<TripMemberDTO>> resp = tripController.getActiveTripMembers(tripId);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals(2, resp.getBody().size());
        assertEquals("alice", resp.getBody().get(0).getUsername());
        assertEquals("bob", resp.getBody().get(1).getUsername());
        verify(tripService).getActiveTripMembers(tripId);
    }

    @Test
    void addMembers_invokesServiceAndReturns204() {
        long tripId = 77L;
        TripMemberRequest req = new TripMemberRequest();
        req.setEmails(List.of("a@x.com", "b@x.com"));

        ResponseEntity<Void> resp = tripController.addMembers(tripId, req);

        verify(tripService).addMember(tripId, req.getEmails());
        assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());
    }

    @Test
    void removeMember_invokesServiceAndReturns204() {
        long tripId = 88L;
        long userId = 99L;

        ResponseEntity<Void> resp = tripController.removeMember(tripId, userId);

        verify(tripService).removeMember(userId, tripId);
        assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());
    }

    // ======= EXPENSE UPDATE & DELETE =======

    @Test
    void updateExpense_returnsUpdatedExpense() {
        long tripId = 10L;
        long expenseId = 55L;
        var req = expenseRequest("Lunch", 80.0);
        var updated = expense(55L, "Lunch", 80.0, 101L, List.of());

        when(expenseService.updateExpense(tripId, expenseId, req)).thenReturn(updated);

        ResponseEntity<ExpenseDTO> resp = tripController.updateExpense(tripId, expenseId, req);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals(55L, resp.getBody().getExpenseId());
        assertEquals("Lunch", resp.getBody().getName());
        assertEquals(80.0, resp.getBody().getAmount());
        verify(expenseService).updateExpense(tripId, expenseId, req);
    }

    @Test
    void deleteExpense_success_returnsNoContent() {
        long expenseId = 999L;
        Expense exp = new Expense();
        exp.setExpenseId(expenseId);
        when(expenseService.findById(expenseId)).thenReturn(Optional.of(exp));

        ResponseEntity<Void> resp = tripController.deleteExpense(expenseId);

        verify(expenseService).findById(expenseId);
        verify(expenseService).deleteExpense(expenseId);
        assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());
    }

    @Test
    void deleteExpense_notFound_throwsRuntimeException() {
        long expenseId = 555L;
        when(expenseService.findById(expenseId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> tripController.deleteExpense(expenseId));
        verify(expenseService).findById(expenseId);
    }

    // ======= ITINERARY DELETE =======

    @Test
    void deleteItinerary_removesItineraryAndMatchingCalendarEvent() {
        long tripId = 3L;
        long itineraryId = 4L;

        Itinerary itinerary = new Itinerary();
        itinerary.setItineraryId(itineraryId);
        itinerary.setName("Tour");
        itinerary.setDate(LocalDateTime.of(2025, 6, 10, 10, 0));

        when(itineraryService.findById(itineraryId)).thenReturn(Optional.of(itinerary));

        CalendarEvent e1 = new CalendarEvent();
        e1.setTitle("Tour");
        e1.setStart(LocalDateTime.of(2025, 6, 10, 10, 0));

        CalendarEvent e2 = new CalendarEvent();
        e2.setTitle("Different");
        e2.setStart(LocalDateTime.of(2025, 6, 10, 10, 0));

        when(calendarEventRepository.findByTripTripId(tripId)).thenReturn(List.of(e1, e2));

        ResponseEntity<Void> resp = tripController.deleteItinerary(tripId, itineraryId);

        verify(calendarEventRepository).delete(e1);
        verify(itineraryService).deleteItinerary(itineraryId);
        assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());
    }

    @Test
    void deleteItinerary_noMatchingEvent_deletesItineraryOnly() {
        long tripId = 3L;
        long itineraryId = 5L;

        Itinerary itinerary = new Itinerary();
        itinerary.setItineraryId(itineraryId);
        itinerary.setName("Tour");
        itinerary.setDate(LocalDateTime.of(2025, 6, 10, 10, 0));

        when(itineraryService.findById(itineraryId)).thenReturn(Optional.of(itinerary));

        CalendarEvent e1 = new CalendarEvent();
        e1.setTitle("Different");
        e1.setStart(LocalDateTime.of(2025, 6, 10, 11, 0));

        when(calendarEventRepository.findByTripTripId(tripId)).thenReturn(List.of(e1));

        ResponseEntity<Void> resp = tripController.deleteItinerary(tripId, itineraryId);

        verify(calendarEventRepository, never()).delete(e1);
        verify(itineraryService).deleteItinerary(itineraryId);
        assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());
    }

    @Test
    void deleteItinerary_notFound_throwsRuntimeException() {
        long tripId = 3L;
        long itineraryId = 44L;

        when(itineraryService.findById(itineraryId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> tripController.deleteItinerary(tripId, itineraryId));
        verify(itineraryService).findById(itineraryId);
    }
}
