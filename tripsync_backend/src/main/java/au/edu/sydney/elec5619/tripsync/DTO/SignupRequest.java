package au.edu.sydney.elec5619.tripsync.DTO;

public class SignupRequest {

    private String email;
    private String password;
    private String username; // optional, can be null or auto-generated

    public SignupRequest() {} // default constructor for JSON deserialization

    public SignupRequest(String email, String password, String username) {
        this.email = email;
        this.password = password;
        this.username = username;
    }

    // Getters and setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
