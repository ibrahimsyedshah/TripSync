package au.edu.sydney.elec5619.tripsync.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "itineraries")
@Getter
@Setter
public class Itinerary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itineraryId; // primary key

    @Column(length = 100)
    private String name; // name of the itinerary item

    @Column
    private LocalDateTime date; // date and time of the itinerary item     

    @ManyToOne
    @JoinColumn(name = "trip_id")
    private Trip trip; // associated trip, foreign key to Trip
}
