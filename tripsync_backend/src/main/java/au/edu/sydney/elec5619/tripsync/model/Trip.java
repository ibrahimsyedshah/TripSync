package au.edu.sydney.elec5619.tripsync.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "trips")
@Getter
@Setter
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long tripId; // primary key

    @Column(length = 100)
    private String title; // trip title

   @Column(name = "image_url", length = 2048)
    private String imageUrl; // URL or path to trip image

    @Column
    private LocalDate date; // date of the trip

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // creator of the trip, foreign key to User

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL)
    private Set<Comment> comments = new HashSet<>(); // comments on the trip

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL)
    private Set<Itinerary> itineraries = new HashSet<>(); // itineraries for the trip

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL)
    private Set<Expense> expenses = new HashSet<>(); // expenses for the trip

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL)
    private Set<TripMember> tripMembers = new HashSet<>(); // members of the trip

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL)
    @com.fasterxml.jackson.annotation.JsonManagedReference
    private Set<CalendarEvent> events = new HashSet<>();
}


