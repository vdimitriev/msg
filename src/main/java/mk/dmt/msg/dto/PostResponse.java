package mk.dmt.msg.dto;

import com.google.cloud.Timestamp;

import java.time.Instant;
import java.time.LocalDateTime;

public class PostResponse {

    private String id;
    private String title;
    private String content;
    private AuthorResponse author;

    public PostResponse() {
    }

    public PostResponse(String id, String title, String content, AuthorResponse author) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.author = author;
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

    public AuthorResponse getAuthor() {
        return author;
    }

    public void setAuthor(AuthorResponse author) {
        this.author = author;
    }

}
