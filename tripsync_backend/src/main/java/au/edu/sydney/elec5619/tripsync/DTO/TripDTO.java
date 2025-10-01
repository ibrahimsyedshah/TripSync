package au.edu.sydney.elec5619.tripsync.DTO;

public class TripDTO {
    private Long tripId;
    private String title;
    private String imageUrl;
    private Long userId;

    public TripDTO(Long tripId, String title, String imageUrl, Long userId) {
        this.tripId = tripId;
        this.title = title;
        this.imageUrl = imageUrl;
        this.userId = userId;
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
}
