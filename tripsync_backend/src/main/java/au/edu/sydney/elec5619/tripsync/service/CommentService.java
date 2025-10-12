package au.edu.sydney.elec5619.tripsync.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import au.edu.sydney.elec5619.tripsync.DTO.CommentDTO;
import au.edu.sydney.elec5619.tripsync.DTO.CommentRequest;
import au.edu.sydney.elec5619.tripsync.model.Comment;
import au.edu.sydney.elec5619.tripsync.model.Trip;
import au.edu.sydney.elec5619.tripsync.model.User;
import au.edu.sydney.elec5619.tripsync.repository.CommentRepository;
import au.edu.sydney.elec5619.tripsync.repository.TripRepository;
import au.edu.sydney.elec5619.tripsync.repository.UserRepository;

@Service
public class CommentService {
    
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    // Fetch all comments belonging to a trip
    public List<CommentDTO> getComments(Long tripId) {
        return commentRepository.findByTripTripId(tripId)
                .stream()
                .map(it -> new CommentDTO(
                        it.getCommentId(),
                        it.getUser().getUsername(),
                        it.getContent(),
                        it.getTimestamp()
                ))
                .collect(Collectors.toList());
    }

    // Create a comment
   @Transactional
    public CommentDTO addComment(Long tripId, Long userId, CommentRequest request) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Comment comment = new Comment();
        comment.setTrip(trip);
        comment.setUser(user);
        comment.setContent(request.getContent());

        Comment saved = commentRepository.save(comment);

        return new CommentDTO(
            saved.getCommentId(), 
            saved.getUser().getUsername(), 
            saved.getContent(),
            saved.getTimestamp());
    }
}
