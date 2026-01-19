package mk.dmt.msg.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CommentRequest {
    @NotBlank(message = "Author is required")
    private String author;

    @NotBlank(message = "Comment body is required")
    @Size(max = 1000, message = "Comment cannot exceed 1000 characters")
    private String body;

    // Getters and setters
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
}
