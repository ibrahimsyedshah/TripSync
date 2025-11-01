package au.edu.sydney.elec5619.tripsync;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;


import au.edu.sydney.elec5619.tripsync.DTO.*;

import org.junit.jupiter.api.Test;

public class DTOTest {
    @Test
    void testTripDTO(){
        TripDTO tripDTO = new TripDTO();
        assertNull(tripDTO.getTripId());
        assertNull(tripDTO.getDate());
        assertNull(tripDTO.getUserId());
        assertNull(tripDTO.getRole());
        assertNull(tripDTO.getImageUrl());
        assertNull(tripDTO.getTitle());

        tripDTO.setTripId(1L);
        LocalDate now = LocalDate.of(2025,12,12);
        tripDTO.setDate(now);
        tripDTO.setUserId(2L);
        tripDTO.setImageUrl("image");
        tripDTO.setRole("admin");
        tripDTO.setTitle("title");

        assertEquals(tripDTO.getTripId(), 1L);
        assertEquals(tripDTO.getDate(), now);
        assertEquals(tripDTO.getUserId(), 2L);
        assertEquals(tripDTO.getImageUrl(), "image");
        assertEquals(tripDTO.getRole(), "admin");
        assertEquals(tripDTO.getTitle(), "title");
    }

    @Test
    void testTripRequest(){
        TripRequest tripRequest = new TripRequest();
        assertNull(tripRequest.getDate());
        assertNull(tripRequest.getUserId());
        assertNull(tripRequest.getImageUrl());
        assertNull(tripRequest.getTitle());

        LocalDate now = LocalDate.of(2025,12,12);
        tripRequest.setDate(now);
        tripRequest.setUserId(2L);
        tripRequest.setImageUrl("image");
        tripRequest.setTitle("title");

        assertEquals(tripRequest.getDate(), now);
        assertEquals(tripRequest.getUserId(), 2L);
        assertEquals(tripRequest.getImageUrl(), "image");
        assertEquals(tripRequest.getTitle(), "title");
    }

    @Test
    void testTripMemberDTO(){
        TripMemberDTO tripMemberDTO = new TripMemberDTO();
        assertNull(tripMemberDTO.getUsername());
        assertEquals(tripMemberDTO.isActive(), false);
        assertNull(tripMemberDTO.getUserId());
        assertNull(tripMemberDTO.getRoleId());
        assertNull(tripMemberDTO.getRole());

        tripMemberDTO.setRole("admin");
        tripMemberDTO.setRoleId(1L);
        tripMemberDTO.setUserId(2L);
        tripMemberDTO.setUsername("username");
        tripMemberDTO.setActive(true);

        assertEquals(tripMemberDTO.getRole(), "admin");
        assertEquals(tripMemberDTO.getRoleId(), 1L);
        assertEquals(tripMemberDTO.getUserId(), 2L);
        assertEquals(tripMemberDTO.getUsername(), "username");
        assertEquals(tripMemberDTO.isActive(), true);
    }

    @Test
    void testUserDTO(){
        UserDTO userDTO = new UserDTO();
        assertNull(userDTO.getUserId());
        assertNull(userDTO.getEmail());
        assertNull(userDTO.getUsername());
        assertNull(userDTO.getProfilePicture());

        userDTO.setUserId(1L);
        userDTO.setEmail("example@gmail.com");
        userDTO.setUsername("username");
        userDTO.setProfilePicture("picture");

        assertEquals(userDTO.getUserId(), 1L);
        assertEquals(userDTO.getEmail(), "example@gmail.com");
        assertEquals(userDTO.getUsername(), "username");
        assertEquals(userDTO.getProfilePicture(), "picture");
    }

    @Test
    void testExpenseDTO(){
        ExpenseDTO expenseDTO = new ExpenseDTO();
        assertNull(expenseDTO.getExpenseId());
        assertNull(expenseDTO.getName());
        assertNull(expenseDTO.getAmount());
        assertNull(expenseDTO.getPaidByUserId());
        assertNull(expenseDTO.getExpenseSplits());

        expenseDTO.setExpenseId(1L);
        expenseDTO.setName("Dinner");
        expenseDTO.setAmount(150.0);
        expenseDTO.setPaidByUserId(2L);
        expenseDTO.setExpenseSplits(List.of(
                new ExpenseSplitDTO(2L, 75.0, true),
                new ExpenseSplitDTO(3L, 75.0, true)
        ));

        assertEquals(expenseDTO.getExpenseId(), 1L);
        assertEquals(expenseDTO.getName(), "Dinner");
        assertEquals(expenseDTO.getAmount(), 150.0);
        assertEquals(expenseDTO.getPaidByUserId(), 2L);
        assertEquals(expenseDTO.getExpenseSplits().size(), 2);
        assertEquals(expenseDTO.getExpenseSplits().get(0).getUserId(), 2L);
        assertEquals(expenseDTO.getExpenseSplits().get(0).getAmount(), 75.0);
    }

    @Test
    void testExpenseSplitDTO(){
        ExpenseSplitRequest expenseSplitRequest = new ExpenseSplitRequest();

        expenseSplitRequest.setUserId(5L);
        expenseSplitRequest.setAmount(75.0);
        expenseSplitRequest.setIncluded(true);

        assertEquals(expenseSplitRequest.getUserId(), 5L);
        assertEquals(expenseSplitRequest.getAmount(), 75.0);
        assertEquals(expenseSplitRequest.getIncluded(), true);
    }


    @Test
    void testEmptyItineraryDTOConstructor() {
        // Create object with empty constructor
        ItineraryDTO dto = new ItineraryDTO();
        assertNull(dto.getItineraryId());
        assertNull(dto.getName());
        assertNull(dto.getDate());
    }

    @Test
    public void testItineraryDTOGettersAndSetters() {
        LocalDateTime now = LocalDateTime.of(2025, 10, 25, 14, 30);
        ItineraryDTO itinerary = new ItineraryDTO(1L, "Trip to Sydney", now);

        // Test getters
        assertEquals(1L, itinerary.getItineraryId());
        assertEquals("Trip to Sydney", itinerary.getName());
        assertEquals(now, itinerary.getDate());

        // Test setters
        itinerary.setItineraryId(2L);
        itinerary.setName("Trip to Melbourne");
        LocalDateTime later = now.plusDays(1);
        itinerary.setDate(later);

        assertEquals(2L, itinerary.getItineraryId());
        assertEquals("Trip to Melbourne", itinerary.getName());
        assertEquals(later, itinerary.getDate());
    }

    @Test
    public void testEmptyCommentRequestConstructor() {
        CommentRequest commentRequest = new CommentRequest();
        assertNull(commentRequest.getContent());
    }

    @Test
    public void testEmptyExpenseSplitDTOConstructor() {
        ExpenseSplitDTO expenseSplitDTO = new ExpenseSplitDTO();
        assertNull(expenseSplitDTO.getUserId());
        assertNull(expenseSplitDTO.getAmount());
        assertNull(expenseSplitDTO.getIncluded());
    }

    @Test
    public void testSignupRequestConstructor() {
        SignupRequest signupRequest = new SignupRequest("example@gmail.com", "password", "username");
        assertEquals("example@gmail.com", signupRequest.getEmail());
        assertEquals("password", signupRequest.getPassword());
        assertEquals("username", signupRequest.getUsername());
    }

    @Test
    public void testTripMemberRequest(){
        TripMemberRequest emptyRequest = new TripMemberRequest();
        assertNull(emptyRequest.getEmails());

        List<String> emails = Arrays.asList("user1@example.com", "user2@example.com");
        emptyRequest.setEmails(emails);
        assertEquals(emails, emptyRequest.getEmails());
        TripMemberRequest request = new TripMemberRequest(emails);
        assertEquals(emails, request.getEmails());
    }

    @Test void testCommentDTO(){
        CommentDTO commentDTO = new CommentDTO();
        assertNull(commentDTO.getCommentId());
        assertNull(commentDTO.getContent());
        assertNull(commentDTO.getUsername());
        assertNull(commentDTO.getTimestamp());

        commentDTO.setCommentId(1L);
        commentDTO.setContent("comment");
        commentDTO.setUsername("username");
        LocalDateTime now = LocalDateTime.of(2025, 10, 25, 14, 30);
        commentDTO.setTimestamp(now);

        assertEquals(commentDTO.getCommentId(), 1L);
        assertEquals(commentDTO.getContent(), "comment");
        assertEquals(commentDTO.getUsername(), "username");
        assertEquals(commentDTO.getTimestamp(), now);
    }
}
