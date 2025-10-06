package au.edu.sydney.elec5619.tripsync.repository;

import au.edu.sydney.elec5619.tripsync.model.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TripMemberRepository extends JpaRepository<TripMember, Long> {}
