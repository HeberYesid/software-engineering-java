package co.edu.unbosque.port;

@FunctionalInterface
public interface EmailValidator {
    boolean isValid(String email);
}
