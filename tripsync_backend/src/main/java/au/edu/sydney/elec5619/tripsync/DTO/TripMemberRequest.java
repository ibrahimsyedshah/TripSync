package au.edu.sydney.elec5619.tripsync.DTO;

import java.util.List;

public class TripMemberRequest {

    private List<String> emails;

    public TripMemberRequest() {}

    public TripMemberRequest(List<String> emails) {
        this.emails = emails;
    }
    
    public List<String> getEmails() { return emails; }
    public void setEmails(List<String> emails) { this.emails = emails; }
}
