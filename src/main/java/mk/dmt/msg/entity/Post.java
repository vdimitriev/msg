package mk.dmt.msg.entity;

import com.google.cloud.Timestamp;

import java.time.LocalDateTime;

public class Post {

    private String id;
    private String title;
    private String content;
    private String authorId;
    private String authorName;
    private String authorEmail;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Post() {
        this.createdAt = Timestamp.now();
        this.updatedAt = Timestamp.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getAuthorEmail() {
        return authorEmail;
    }

    public void setAuthorEmail(String authorEmail) {
        this.authorEmail = authorEmail;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Post post = (Post) o;

        // Two persisted entities are equal if their ids are equal.
        // Transient entities (id == null) are not considered equal to other instances.
        if (id == null || post.id == null) return false;
        return id.equals(post.id);
    }

    @Override
    public int hashCode() {
        // Use id's hash when available; otherwise use identity hash for a stable value
        // while the entity is transient.
        return id != null ? id.hashCode() : System.identityHashCode(this);
    }
}
