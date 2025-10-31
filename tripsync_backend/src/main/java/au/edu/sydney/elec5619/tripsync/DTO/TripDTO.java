package au.edu.sydney.elec5619.tripsync.DTO;

import java.time.LocalDate;

public class TripDTO {
    private Long tripId;
    private String title;
    private String imageUrl;
    private Long userId;
    private LocalDate date;
    private String role;

    public TripDTO() {}

    public TripDTO(Long tripId, String title, String imageUrl, Long userId, LocalDate date, String role) {
        this.tripId = tripId;
        this.title = title;
        this.imageUrl = imageUrl;
        this.userId = userId;
        this.date = date;
        this.role = role;
    }

    public Long getTripId() {
        return tripId;
    }

    public void setTripId(Long id) {
        this.tripId = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String url) {
        this.imageUrl = url;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDate getDate() { return date; }

    public void setDate(LocalDate date) { this.date = date; }

    public String getRole() { return role; }

    public void setRole(String role) { this.role = role; }
}
