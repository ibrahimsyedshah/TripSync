package au.edu.sydney.elec5619.tripsync.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import au.edu.sydney.elec5619.tripsync.model.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByTripTripId(Long tripId);
}
