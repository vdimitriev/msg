package mk.dmt.msg.controller;

import jakarta.validation.Valid;
import mk.dmt.msg.dto.CommentRequest;
import mk.dmt.msg.entity.Comment;
import mk.dmt.msg.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/messages/{messageId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<Comment> addComment(
            @PathVariable String messageId,
            @Valid @RequestBody CommentRequest request) throws ExecutionException, InterruptedException {
        Comment comment = commentService.addComment(messageId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }

    @GetMapping
    public ResponseEntity<List<Comment>> getComments(@PathVariable String messageId)
            throws ExecutionException, InterruptedException {
        List<Comment> comments = commentService.getCommentsByMessageId(messageId);
        return ResponseEntity.ok(comments);
    }
}
