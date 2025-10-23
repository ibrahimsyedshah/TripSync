package au.edu.sydney.elec5619.tripsync;

import au.edu.sydney.elec5619.tripsync.controller.CalendarEventController;
import au.edu.sydney.elec5619.tripsync.model.CalendarEvent;
import au.edu.sydney.elec5619.tripsync.model.Trip;
import au.edu.sydney.elec5619.tripsync.repository.CalendarEventRepository;
import au.edu.sydney.elec5619.tripsync.repository.TripRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CalendarControllerTest {

    @Mock
    private CalendarEventRepository eventRepository;

    @Mock
    private TripRepository tripRepository;

    @InjectMocks
    private CalendarEventController controller;

    private Trip trip;
    private CalendarEvent event;

    @BeforeEach
    void setup() {
        trip = new Trip();
        trip.setTripId(1L);

        event = new CalendarEvent();
        event.setTitle("Dinner");
        event.setStart(LocalDateTime.of(2025, 1, 1, 18, 0));
        event.setEndTime(LocalDateTime.of(2025, 1, 1, 19, 0));
    }

    // GET /api/trip/{tripId}/calendar-events
    @Test
    void getEvents_returnsListOfEvents() {
        when(eventRepository.findByTripTripId(1L)).thenReturn(List.of(event));

        List<CalendarEvent> result = controller.getEvents(1L);

        assertThat(result).hasSize(1);
        verify(eventRepository).findByTripTripId(1L);
    }

    // POST addEvent (success)
    @Test
    void addEvent_success() {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(eventRepository.save(any(CalendarEvent.class))).thenReturn(event);

        CalendarEvent newEvent = new CalendarEvent();
        newEvent.setTitle("Meeting");
        newEvent.setStart(LocalDateTime.of(2025, 2, 2, 10, 0));
        newEvent.setEndTime(LocalDateTime.of(2025, 2, 2, 11, 0));

        CalendarEvent result = controller.addEvent(1L, newEvent);

        assertThat(result).isEqualTo(event);
        verify(tripRepository).findById(1L);
        verify(eventRepository).save(any(CalendarEvent.class));
    }

    // POST addEvent (auto endTime when null)
    @Test
    void addEvent_autoSetsEndTimeWhenMissing() {
        when(tripRepository.findById(1L)).thenReturn(Optional.of(trip));
        when(eventRepository.save(any(CalendarEvent.class))).thenAnswer(inv -> inv.getArgument(0));

        CalendarEvent newEvent = new CalendarEvent();
        newEvent.setStart(LocalDateTime.of(2025, 3, 10, 14, 0));

        CalendarEvent savedEvent = controller.addEvent(1L, newEvent);

        assertThat(savedEvent.getEndTime()).isEqualTo(newEvent.getStart().plusHours(1));
        verify(eventRepository).save(newEvent);
    }

    // POST addEvent (trip not found)
    @Test
    void addEvent_tripNotFound_throwsException() {
        when(tripRepository.findById(99L)).thenReturn(Optional.empty());

        CalendarEvent newEvent = new CalendarEvent();
        newEvent.setTitle("Invalid");

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> controller.addEvent(99L, newEvent));

        assertThat(ex.getMessage()).isEqualTo("Trip not found");
        verify(tripRepository).findById(99L);
        verify(eventRepository, never()).save(any());
    }

    // DELETE deleteEvent (success)
    @Test
    void deleteEvent_success() {
        when(eventRepository.findById(123L)).thenReturn(Optional.of(event));

        controller.deleteEvent(1L, 123L);

        verify(eventRepository).findById(123L);
        verify(eventRepository).delete(event);
    }

    // DELETE deleteEvent (not found)
    @Test
    void deleteEvent_notFound_throwsException() {
        when(eventRepository.findById(456L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> controller.deleteEvent(1L, 456L));

        verify(eventRepository).findById(456L);
        verify(eventRepository, never()).delete(any());
    }

    // GET exportCalendar (with valid event)
    @Test
    void exportCalendar_generatesIcsFile() {
        CalendarEvent e1 = new CalendarEvent();
        e1.setTitle("Breakfast");
        e1.setStart(LocalDateTime.of(2025, 1, 1, 8, 0));
        e1.setEndTime(LocalDateTime.of(2025, 1, 1, 9, 0));

        when(eventRepository.findByTripTripId(1L)).thenReturn(List.of(e1));

        ResponseEntity<byte[]> response = controller.exportCalendar(1L);

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(response.getHeaders().getFirst("Content-Disposition"))
                .contains("trip_calendar.ics");

        String body = new String(Objects.requireNonNull(response.getBody()), StandardCharsets.UTF_8);
        assertThat(body)
                .contains("BEGIN:VCALENDAR")
                .contains("SUMMARY:Breakfast")
                .contains("DTSTART;TZID=Australia/Sydney:")
                .contains("DTEND;TZID=Australia/Sydney:")
                .contains("END:VEVENT")
                .contains("END:VCALENDAR");

        verify(eventRepository).findByTripTripId(1L);
    }

    // GET exportCalendar (skips event with null start)
    @Test
    void exportCalendar_skipsEventsWithNoStart() {
        CalendarEvent invalid = new CalendarEvent();
        invalid.setTitle("No start"); // start is null

        when(eventRepository.findByTripTripId(1L)).thenReturn(List.of(invalid));

        ResponseEntity<byte[]> response = controller.exportCalendar(1L);

        String body = new String(Objects.requireNonNull(response.getBody()), StandardCharsets.UTF_8);

        assertThat(body)
                .contains("BEGIN:VCALENDAR")
                .doesNotContain("No start")
                .contains("END:VCALENDAR");
    }
}
