package mk.dmt.msg.service;

import mk.dmt.msg.entity.User;
import mk.dmt.msg.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findByEmail(String email) throws ExecutionException, InterruptedException {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findByGoogleId(String googleId) throws ExecutionException, InterruptedException {
        return userRepository.findByGoogleId(googleId);
    }

    public Optional<User> findById(String id) throws ExecutionException, InterruptedException {
        return userRepository.findById(id);
    }

    public User createOrUpdateUser(String googleId, String email, String name) throws ExecutionException, InterruptedException {
        Optional<User> existingUser = userRepository.findByGoogleId(googleId);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            user.setEmail(email);
            user.setName(name);
            return userRepository.save(user);
        } else {
            User newUser = new User();
            newUser.setGoogleId(googleId);
            newUser.setEmail(email);
            newUser.setName(name);
            return userRepository.save(newUser);
        }
    }
}
