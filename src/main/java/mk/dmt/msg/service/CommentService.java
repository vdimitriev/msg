package mk.dmt.msg.service;

import mk.dmt.msg.dto.CommentRequest;
import mk.dmt.msg.entity.Comment;
import mk.dmt.msg.repository.CommentRepository;
import mk.dmt.msg.repository.PostRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ExecutionException;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository PostRepository;

    public CommentService(CommentRepository commentRepository, PostRepository PostRepository) {
        this.commentRepository = commentRepository;
        this.PostRepository = PostRepository;
    }

    public Comment addComment(String messageId, CommentRequest request) throws ExecutionException, InterruptedException {
        // Verify message exists
        var message = PostRepository.findById(messageId);
        if (message == null) {
            throw new IllegalArgumentException("Message not found with id: " + messageId);
        }

        Comment comment = new Comment();
        comment.setPostId(messageId);
        comment.setAuthor(request.getAuthor());
        comment.setBody(request.getBody());

        return commentRepository.save(comment);
    }

    public List<Comment> getCommentsByMessageId(String postId) throws ExecutionException, InterruptedException {
        return commentRepository.findByMessageId(postId);
    }
}
