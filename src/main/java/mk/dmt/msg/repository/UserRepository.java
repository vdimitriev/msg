package mk.dmt.msg.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import mk.dmt.msg.entity.User;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Repository
public class UserRepository {

    private final Firestore firestore;
    private final CollectionReference usersCollection;

    public UserRepository(Firestore firestore) {
        this.firestore = firestore;
        this.usersCollection = firestore.collection("users");
    }

    public User save(User user) throws ExecutionException, InterruptedException {
        if (user.getId() == null) {
            // Create new document with auto-generated ID
            DocumentReference docRef = usersCollection.document();
            user.setId(docRef.getId());
            docRef.set(user).get();
        } else {
            // Update existing document
            usersCollection.document(user.getId()).set(user).get();
        }
        return user;
    }

    public Optional<User> findById(String id) throws ExecutionException, InterruptedException {
        DocumentSnapshot document = usersCollection.document(id).get().get();
        if (document.exists()) {
            return Optional.of(document.toObject(User.class));
        }
        return Optional.empty();
    }

    public Optional<User> findByEmail(String email) throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> query = usersCollection.whereEqualTo("email", email).get();
        List<QueryDocumentSnapshot> documents = query.get().getDocuments();
        if (!documents.isEmpty()) {
            return Optional.of(documents.get(0).toObject(User.class));
        }
        return Optional.empty();
    }

    public Optional<User> findByGoogleId(String googleId) throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> query = usersCollection.whereEqualTo("googleId", googleId).get();
        List<QueryDocumentSnapshot> documents = query.get().getDocuments();
        if (!documents.isEmpty()) {
            return Optional.of(documents.get(0).toObject(User.class));
        }
        return Optional.empty();
    }

    public boolean existsByEmail(String email) throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> query = usersCollection.whereEqualTo("email", email).get();
        return !query.get().getDocuments().isEmpty();
    }

    public void deleteById(String id) throws ExecutionException, InterruptedException {
        usersCollection.document(id).delete().get();
    }
}
