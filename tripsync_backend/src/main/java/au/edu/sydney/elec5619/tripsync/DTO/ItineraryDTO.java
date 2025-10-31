package au.edu.sydney.elec5619.tripsync.DTO;

import java.time.LocalDateTime;
public class ItineraryDTO {
    private Long itineraryId;
    private String name;
    private LocalDateTime date;

    public ItineraryDTO() {}

    public ItineraryDTO(Long itineraryId, String name, LocalDateTime date) {
        this.itineraryId = itineraryId;
        this.name = name;
        this.date = date;
    }

    public Long getItineraryId() { return itineraryId; }

    public void setItineraryId(Long itineraryId) { this.itineraryId = itineraryId; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public LocalDateTime getDate() { return date; }

    public void setDate(LocalDateTime date) { this.date = date; }
}
