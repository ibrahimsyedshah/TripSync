package au.edu.sydney.elec5619.tripsync;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import au.edu.sydney.elec5619.tripsync.DTO.CommentDTO;
import au.edu.sydney.elec5619.tripsync.DTO.CommentRequest;
import au.edu.sydney.elec5619.tripsync.model.Comment;
import au.edu.sydney.elec5619.tripsync.model.Trip;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.repository.CommentRepository;
import au.edu.sydney.elec5619.tripsync.repository.TripRepository;
import au.edu.sydney.elec5619.tripsync.repository.UserRepository;
import au.edu.sydney.elec5619.tripsync.service.CommentService;

@ExtendWith(MockitoExtension.class)
public class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private TripRepository tripRepository;

    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private CommentService commentService;

    private static User user(long id, String name) {
        User user = new User();
        user.setUserId(id);
        user.setUsername(name); // adjust if you don’t have this field
        return user;
    }

    private static Trip trip(long id) {
        Trip trip = new Trip();
        trip.setTripId(id);
        return trip;
    }

    private static Comment comment(long id, Trip t, String username, String content, LocalDateTime ts) {
        Comment comment = new Comment();
        comment.setCommentId(id);
        comment.setTrip(t);
        comment.setUser(user(43L, username));
        comment.setContent(content); 
        comment.setTimestamp(ts);
        return comment;
    }

    // ======= FETCH COMMENTS =======

    //Fetch all comments and the list must not be empty
    @Test
    void getCommentsByTripId_returnsANoneEmptyList() {
        Long tripId = 1001L;
        Trip trip = trip(tripId);
        LocalDateTime timestamp1 = Instant.parse("2025-01-01T10:00:00Z")
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime();
        LocalDateTime timestamp2 = Instant.parse("2025-01-01T10:05:00Z")
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime();

        Comment c1 = comment(1L, trip, "alice", "First!",  timestamp1);
        Comment c2 = comment(2L, trip, "bob",   "Second!", timestamp2);

        when(commentRepository.findByTripTripId(tripId))
                .thenReturn(List.of(c1, c2));

        List<CommentDTO> result = commentService.getComments(tripId);

        assertThat(result).hasSize(2);

        CommentDTO d1 = result.get(0);
        assertThat(d1.getCommentId()).isEqualTo(1L);
        assertThat(d1.getUsername()).isEqualTo("alice");
        assertThat(d1.getContent()).isEqualTo("First!");
        assertThat(d1.getTimestamp()).isEqualTo(timestamp1);

        CommentDTO d2 = result.get(1);
        assertThat(d2.getCommentId()).isEqualTo(2L);
        assertThat(d2.getUsername()).isEqualTo("bob");
        assertThat(d2.getContent()).isEqualTo("Second!");
        assertThat(d2.getTimestamp()).isEqualTo(timestamp2);

        verify(commentRepository, times(1)).findByTripTripId(tripId);
        verifyNoMoreInteractions(commentRepository);
    }

    // Return empty list if there is no comment
    @Test
    void getCommentsByTrip_empty_returnsEmptyList() {
        long tripId = 6L;
        when(commentRepository.findByTripTripId(tripId)).thenReturn(List.of());

        var out = commentService.getComments(tripId);

        assertTrue(out.isEmpty());
        verify(commentRepository).findByTripTripId(tripId);
    }

    @Test
    void addComment_success_persists_andReturnsDto() {
        // Arrange
        long userId = 7L, tripId = 1001L;
        CommentRequest request = new CommentRequest("Great trip!");
        User user = user(userId, "alice");
        Trip trip = trip(tripId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));

        // Simulate repository assigning id & timestamp
        LocalDateTime fixed = Instant.parse("2025-01-01T10:00:00Z")
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime();
        when(commentRepository.save(any(Comment.class))).thenAnswer(inv -> {
            Comment comment = inv.getArgument(0, Comment.class);
            comment.setCommentId(123L);          // DB-generated id
            comment.setTimestamp(fixed);         // set timestamp (adjust if you use LocalDateTime/OffsetDateTime)
            return comment;
        });

        // Act
        CommentDTO dto = commentService.addComment(tripId, userId, request);

        // Assert DTO fields
        assertThat(dto).isNotNull();
        assertThat(dto.getCommentId()).isEqualTo(123L);
        assertThat(dto.getUsername()).isEqualTo("alice");
        assertThat(dto.getContent()).isEqualTo("Great trip!");
        assertThat(dto.getTimestamp()).isEqualTo(fixed);

        // Verify we saved the right entity
        ArgumentCaptor<Comment> captor = ArgumentCaptor.forClass(Comment.class);
        verify(commentRepository).save(captor.capture());
        Comment saved = captor.getValue();
        assertThat(saved.getTrip()).isSameAs(trip);
        assertThat(saved.getUser()).isSameAs(user);
        assertThat(saved.getContent()).isEqualTo("Great trip!");

        // Verify lookups
        verify(userRepository).findById(userId);
        verify(tripRepository).findById(tripId);
        verifyNoMoreInteractions(userRepository, tripRepository);
    }

    // An error must be thrown if no trip found 
    @Test
    void addComment_tripNotFound_throws_andDoesNotSave() {
        long tripId = 123L, userId = 50L;
        CommentRequest request = new CommentRequest("Great trip!");
        when(tripRepository.findById(tripId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
            () -> commentService.addComment(tripId, userId, request));

        verify(userRepository, never()).findById(anyLong());
        verify(commentRepository, never()).save(any());
    }

    // An error must be thrown if no user found
    @Test
    void addComment_userNotFound_throws_andDoesNotSave() {
        long tripId = 123L, userId = 50L;
        CommentRequest request = new CommentRequest("Great trip!");
        when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip(tripId)));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
            () -> commentService.addComment(tripId, userId, request));

        verify(commentRepository, never()).save(any());
    }
}
