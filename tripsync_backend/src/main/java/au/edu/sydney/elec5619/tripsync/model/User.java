package au.edu.sydney.elec5619.tripsync.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {
    
    @Id // primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // generates unique IDs automatically
    @Column(name = "user_id", unique = true, nullable = false)
    private Long userId;

    @Column(length = 100, unique = true, nullable = false)
    private String email; // unique email for each user

    @Column(length = 100, nullable = false)
    private String password; // hashed password

    @Column(length = 100, nullable = false)
    private String username; // username

    @Column(name = "profile_picture", length = 500)
    private String profilePicture; // URL or path to profile picture

    @Column(name = "is_deleted")
    private Boolean isDeleted = false; // soft delete flag

    @Column(name = "creation_date")
    private LocalDateTime creationDate = LocalDateTime.now(); // account creation timestamp

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Relationships
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private Set<Trip> trips = new HashSet<>(); // trips created by the user

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private Set<Comment> comments = new HashSet<>(); // comments made by the user

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private Set<TripMember> tripMembers = new HashSet<>(); // trips the user is a member of
}
