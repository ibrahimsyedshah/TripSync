package au.edu.sydney.elec5619.tripsync.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "trip_members")
@Getter
@Setter
public class TripMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roleId; // primary key

    @Column(length = 20)
    private String role; // role of the member (e.g., "admin", "editor", "viewer")

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user; // associated user, foreign key to User

    @ManyToOne
    @JoinColumn(name = "trip_id")
    private Trip trip; // associated trip, foreign key to Trip

    @Column
    private LocalDateTime timestamp = LocalDateTime.now(); // time the member was added/updated

    @Column
    private boolean isActive = true; // whether the member is active in the trip
}
