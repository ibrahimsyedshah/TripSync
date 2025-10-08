package au.edu.sydney.elec5619.tripsync.repository;

import au.edu.sydney.elec5619.tripsync.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TripMemberRepository extends JpaRepository<TripMember, Long> {
    List<TripMember> findByUserUserId(Long userId);
}
