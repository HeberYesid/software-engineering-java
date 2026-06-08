package co.edu.unbosque.resilience;

public class RateLimitException extends RuntimeException {
    public RateLimitException(String message) {
        super(message);
    }
}