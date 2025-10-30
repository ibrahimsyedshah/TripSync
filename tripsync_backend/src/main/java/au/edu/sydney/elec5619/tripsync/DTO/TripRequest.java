package au.edu.sydney.elec5619.tripsync.DTO;

import java.time.LocalDate;

public class TripRequest {
    private String title;
    private String imageUrl;
    private Long userId;

    private LocalDate date;

    public TripRequest() {}

    public TripRequest(String title, String imageUrl, Long userId, LocalDate date) {
        this.title = title;
        this.imageUrl = imageUrl;
        this.userId = userId;
        this.date = date;
    }

    // Getters and setters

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

    public void setUserId(Long id) {
        this.userId = id;
    }

    public LocalDate getDate() { return date; }

    public void setDate(LocalDate date) { this.date = date; }
}
