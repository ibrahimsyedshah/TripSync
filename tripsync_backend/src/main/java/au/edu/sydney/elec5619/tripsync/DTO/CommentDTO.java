package au.edu.sydney.elec5619.tripsync.DTO;

import java.time.LocalDateTime;

public class CommentDTO {
    private Long commentId;
    private String username;
    private String content;
    private LocalDateTime timestamp;

    public CommentDTO() {}

    public CommentDTO(Long commentId, String username, String content, LocalDateTime timestamp) {
        this.commentId = commentId;
        this.username = username;
        this.content = content;
        this.timestamp = timestamp;
    }

    public Long getCommentId() { return commentId; }
    public void setCommentId(Long id) { this.commentId = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public LocalDateTime getTimestamp() { return timestamp; } 
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
