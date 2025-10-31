package au.edu.sydney.elec5619.tripsync.DTO;

import java.time.LocalDateTime;

public class ItineraryRequest {
    private String name;
    private LocalDateTime date;

    public ItineraryRequest() {}

    public String getName() { return this.name; }

    public void setName(String name) { this.name = name; }

    public LocalDateTime getDate() { return this.date; }

    public void setDate(LocalDateTime date) { this.date = date; }
}
