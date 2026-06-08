package co.edu.unbosque.service;

import co.edu.unbosque.model.User;
import co.edu.unbosque.port.EmailValidator;
import co.edu.unbosque.port.UserRepository;
import co.edu.unbosque.result.Result;
import java.util.Objects;
import java.util.UUID;

public class UserService {
    private final UserRepository repository;
    private final EmailValidator emailValidator;

    public UserService(UserRepository repository, EmailValidator emailValidator) {
        this.repository = Objects.requireNonNull(repository, "repository is required");
        this.emailValidator = Objects.requireNonNull(emailValidator, "emailValidator is required");
    }

    public Result<User, UserException> findById(String userId) {
        if (userId == null || userId.isBlank()) {
            return Result.err(new UserException("userId inválido: " + userId));
        }
        return repository.findById(userId)
                .<Result<User, UserException>>map(Result::ok)
                .orElseGet(() -> Result.err(new UserException("Usuario no encontrado: " + userId)));
    }

    public Result<User, UserException> register(String email, String name) {
        if (!emailValidator.isValid(email)) {
            return Result.err(new UserException("Email inválido: " + email));
        }
        if (repository.existsByEmail(email)) {
            return Result.err(new UserException("Email ya registrado: " + email));
        }
        User user = new User(UUID.randomUUID().toString(), email, name);
        repository.save(user);
        return Result.ok(user);
    }
}
