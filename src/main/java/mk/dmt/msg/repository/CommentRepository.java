package mk.dmt.msg.repository;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import mk.dmt.msg.entity.Comment;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Repository
public class CommentRepository {

    private final Firestore firestore;
    private static final String COLLECTION_NAME = "comments";

    public CommentRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    public Comment save(Comment comment) throws ExecutionException, InterruptedException {
        var docRef = firestore.collection(COLLECTION_NAME).document();
        comment.setId(docRef.getId());
        docRef.set(comment).get();
        return comment;
    }

    public List<Comment> findByMessageId(String postId) throws ExecutionException, InterruptedException {
        return firestore.collection(COLLECTION_NAME)
                .whereEqualTo("postId", postId)
                .get()
                .get()
                .getDocuments()
                .stream()
                .map(doc -> doc.toObject(Comment.class))
                .collect(Collectors.toList());
    }
}
