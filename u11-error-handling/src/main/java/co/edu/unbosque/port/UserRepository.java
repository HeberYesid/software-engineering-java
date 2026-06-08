package co.edu.unbosque.port;

import co.edu.unbosque.model.User;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findById(String userId);

    boolean existsByEmail(String email);

    void save(User user);
}
