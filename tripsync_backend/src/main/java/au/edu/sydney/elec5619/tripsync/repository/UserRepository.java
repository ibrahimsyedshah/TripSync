package au.edu.sydney.elec5619.tripsync.repository;

import au.edu.sydney.elec5619.tripsync.DTO.ExpenseSplitDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import au.edu.sydney.elec5619.tripsync.model.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    @Modifying
    @Query("UPDATE User u SET u.username = :username WHERE u.userId = :userId")
    int updateUsernameById(@Param("userId") Long userId, @Param("username") String username);

    @Modifying
    @Query("UPDATE User u SET u.email = :email WHERE u.userId = :userId")
    int updateEmailById(@Param("userId") Long userId, @Param("email") String email);

    @Modifying
    @Query("UPDATE User u SET u.profilePicture = :profilePicture WHERE u.userId = :userId")
    int updateProfilePictureById(@Param("userId") Long userId, @Param("profilePicture") String profilePicture);

    @Modifying
    @Query("UPDATE User u SET u.password = :password WHERE u.userId = :userId")
    int updatePasswordById(@Param("userId") Long userId, @Param("password") String password);
}