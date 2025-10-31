package au.edu.sydney.elec5619.tripsync.DTO;

public class TripMemberDTO {
    private Long roleId;
    private String role;
    private Long userId;
    private String username;
    private boolean isActive;

    public TripMemberDTO() {}

    public TripMemberDTO(Long roleId, String role, Long userId, String username, boolean isActive) {
        this.roleId = roleId;
        this.role = role;
        this.userId = userId;
        this.username = username;
        this.isActive = isActive;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getRole() { return role; }

    public void setRole(String role) { this.role = role; }

    public Long getUserId() { return userId; }

    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }

    public void setUsername(String username) { this.username = username; }

    public boolean isActive() { return isActive; }

    public void setActive(boolean active) { isActive = active; }

}
