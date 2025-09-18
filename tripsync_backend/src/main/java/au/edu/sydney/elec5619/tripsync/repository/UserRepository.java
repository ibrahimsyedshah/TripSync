package au.edu.sydney.elec5619.tripsync.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import au.edu.sydney.elec5619.tripsync.model.*;
import java.util.Optional;

// Repository interface for database operations on User entities
public interface UserRepository extends JpaRepository<User, Long> {
    // Add custom query methods if needed
    Optional<User> findByEmail(String email);
}
