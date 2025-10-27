package au.edu.sydney.elec5619.tripsync;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import au.edu.sydney.elec5619.tripsync.DTO.*;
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
public class DTOTest {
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

    private ExpenseSplitDTO expenseSplit(Long userId, Double amount, Boolean included) {
        return new ExpenseSplitDTO(userId, amount, included);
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
}
