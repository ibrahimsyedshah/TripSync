package au.edu.sydney.elec5619.tripsync;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import au.edu.sydney.elec5619.tripsync.model.CalendarEvent;
import au.edu.sydney.elec5619.tripsync.model.Trip;

public class CalendarEventTest {

    private CalendarEvent event;
    private Trip trip;
    private LocalDateTime start;
    private LocalDateTime end;

    @BeforeEach
    void setup() {
        trip = new Trip();
        trip.setTripId(10L);

        start = LocalDateTime.of(2025, 1, 1, 9, 0);
        end = LocalDateTime.of(2025, 1, 1, 10, 0);

        event = new CalendarEvent("Meeting", start, end, trip);
    }

    @Test
    void constructor_initialisesFieldsCorrectly() {
        assertThat(event.getTitle()).isEqualTo("Meeting");
        assertThat(event.getStart()).isEqualTo(start);
        assertThat(event.getEndTime()).isEqualTo(end);
        assertThat(event.getTrip()).isEqualTo(trip);
    }

    @Test
    void settersAndGetters_workAsExpected() {
        LocalDateTime newStart = LocalDateTime.of(2025, 1, 2, 14, 0);
        LocalDateTime newEnd = LocalDateTime.of(2025, 1, 2, 15, 0);
        Trip newTrip = new Trip();
        newTrip.setTripId(20L);

        event.setTitle("Lunch");
        event.setStart(newStart);
        event.setEndTime(newEnd);
        event.setTrip(newTrip);

        assertThat(event.getTitle()).isEqualTo("Lunch");
        assertThat(event.getStart()).isEqualTo(newStart);
        assertThat(event.getEndTime()).isEqualTo(newEnd);
        assertThat(event.getTrip()).isEqualTo(newTrip);
    }

    @Test
    void defaultConstructor_createsEmptyObject() {
        CalendarEvent empty = new CalendarEvent();
        assertThat(empty.getTitle()).isNull();
        assertThat(empty.getStart()).isNull();
        assertThat(empty.getEndTime()).isNull();
        assertThat(empty.getTrip()).isNull();
    }
}
