package co.edu.unbosque.service;

import static org.assertj.core.api.Assertions.assertThat;

import co.edu.unbosque.model.User;
import co.edu.unbosque.port.EmailValidator;
import co.edu.unbosque.port.UserRepository;
import co.edu.unbosque.result.Result;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserServiceTest {

    private InMemoryUserRepository repository;
    private EmailValidator validator;
    private UserService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        validator = email -> email != null && email.contains("@");
        service = new UserService(repository, validator);
    }

    @Test
    void findById_returnsErrWhenIdIsBlank() {
        Result<User, UserException> result = service.findById(" ");

        assertThat(result.isErr()).isTrue();
    }

    @Test
    void findById_returnsErrWhenUserDoesNotExist() {
        Result<User, UserException> result = service.findById("missing");

        assertThat(result.isErr()).isTrue();
    }

    @Test
    void findById_returnsOkWhenUserExists() {
        User user = new User("U-1", "john@site.com", "John");
        repository.save(user);

        Result<User, UserException> result = service.findById("U-1");

        assertThat(result.isOk()).isTrue();
        assertThat(result.getOrThrow()).isEqualTo(user);
    }

    @Test
    void register_returnsErrWhenEmailIsInvalid() {
        Result<User, UserException> result = service.register("invalid", "John");

        assertThat(result.isErr()).isTrue();
    }

    @Test
    void register_returnsErrWhenEmailAlreadyExists() {
        repository.save(new User("U-1", "john@site.com", "John"));

        Result<User, UserException> result = service.register("john@site.com", "Jane");

        assertThat(result.isErr()).isTrue();
    }

    @Test
    void register_returnsOkAndPersistsUser() {
        Result<User, UserException> result = service.register("new@site.com", "New");

        assertThat(result.isOk()).isTrue();
        assertThat(repository.existsByEmail("new@site.com")).isTrue();
    }

    private static class InMemoryUserRepository implements UserRepository {
        private final Map<String, User> usersById = new HashMap<>();
        private final Map<String, User> usersByEmail = new HashMap<>();

        @Override
        public Optional<User> findById(String userId) {
            return Optional.ofNullable(usersById.get(userId));
        }

        @Override
        public boolean existsByEmail(String email) {
            return usersByEmail.containsKey(email);
        }

        @Override
        public void save(User user) {
            usersById.put(user.id(), user);
            usersByEmail.put(user.email(), user);
        }
    }
}
