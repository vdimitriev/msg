package mk.dmt.msg.entity;

import com.google.cloud.Timestamp;

public class Comment {
    private String id;
    private String postId;
    private String author;
    private String body;
    private Timestamp createdAt;

    public Comment() {
        this.createdAt = Timestamp.now();
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPostId() { return postId; }
    public void setPostId(String postId) { this.postId = postId; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
