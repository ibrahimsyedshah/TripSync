package au.edu.sydney.elec5619.tripsync.DTO;

// Data Transfer Object for User to expose only necessary fields
public class UserDTO {
    private Long userId;
    private String email;
    private String username;
    private String profilePicture;

    public UserDTO() {}

    // Constructor
    public UserDTO(Long userId, String email, String username, String profilePicture) {
        this.userId = userId;
        this.email = email;
        this.username = username;
        this.profilePicture = profilePicture;
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getProfilePicture() {
        return profilePicture;
    }
    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }
}
