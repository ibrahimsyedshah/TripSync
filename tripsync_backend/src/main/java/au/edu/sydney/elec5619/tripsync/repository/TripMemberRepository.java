package au.edu.sydney.elec5619.tripsync.repository;

import au.edu.sydney.elec5619.tripsync.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TripMemberRepository extends JpaRepository<TripMember, Long> {
    // Find all trips a certain user is a member of
    List<TripMember> findByUserUserId(Long userId);

    // Find all members of a certain trip
    List<TripMember> findByTripTripId(Long tripId);

    // Find all active members of a certain trip
    List<TripMember> findByTripTripIdAndIsActiveTrue(Long tripId);

    //Find role id for a trip
    Optional<TripMember> findByUser_UserIdAndTrip_TripId(Long userId, Long tripId);
}
