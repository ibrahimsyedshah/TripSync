package au.edu.sydney.elec5619.tripsync.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
@Getter
@Setter
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long commentId; // primary key

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user; // author of the comment, foreign key to User

    @ManyToOne
    @JoinColumn(name = "trip_id")
    private Trip trip; // trip the comment is associated with, foreign key to Trip

    @Column(columnDefinition = "TEXT")
    private String content; // comment text

    @Column
    private LocalDateTime timestamp = LocalDateTime.now(); // time the comment was made
}
