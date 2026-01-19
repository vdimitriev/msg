package mk.dmt.msg.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import mk.dmt.msg.entity.Post;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Repository
public class PostRepository {

    private final Firestore firestore;
    private final CollectionReference postsCollection;

    public PostRepository(Firestore firestore) {
        this.firestore = firestore;
        this.postsCollection = firestore.collection("posts");
    }

    public Post save(Post post) throws ExecutionException, InterruptedException {
        if (post.getId() == null) {
            // Create new document with auto-generated ID
            DocumentReference docRef = postsCollection.document();
            post.setId(docRef.getId());
            docRef.set(post).get();
        } else {
            // Update existing document
            postsCollection.document(post.getId()).set(post).get();
        }
        return post;
    }

    public Optional<Post> findById(String id) throws ExecutionException, InterruptedException {
        DocumentSnapshot document = postsCollection.document(id).get().get();
        if (document.exists()) {
            return Optional.ofNullable(document.toObject(Post.class));
        }
        return Optional.empty();
    }

    public List<Post> findAllByOrderByCreatedAtDesc() throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> query = postsCollection.orderBy("createdAt", Query.Direction.DESCENDING).get();
        List<Post> posts = new ArrayList<>();
        for (DocumentSnapshot document : query.get().getDocuments()) {
            posts.add(document.toObject(Post.class));
        }
        return posts;
    }

    public List<Post> findByAuthorIdOrderByCreatedAtDesc(String authorId) throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> query = postsCollection
                .whereEqualTo("authorId", authorId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get();
        List<Post> posts = new ArrayList<>();
        for (DocumentSnapshot document : query.get().getDocuments()) {
            posts.add(document.toObject(Post.class));
        }
        return posts;
    }

    public Optional<Post> findByIdAndAuthorId(String id, String authorId) throws ExecutionException, InterruptedException {
        DocumentSnapshot document = postsCollection.document(id).get().get();
        if (document.exists()) {
            Post post = document.toObject(Post.class);
            if (post != null && post.getAuthorId().equals(authorId)) {
                return Optional.of(post);
            }
        }
        return Optional.empty();
    }

    public void deleteById(String id) throws ExecutionException, InterruptedException {
        postsCollection.document(id).delete().get();
    }

    public void delete(Post post) throws ExecutionException, InterruptedException {
        deleteById(post.getId());
    }
}
