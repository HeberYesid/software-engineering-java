package co.edu.unbosque.scheduler.domain.service;

/**
 * Error semántico del scheduler cuando una instancia viola las precondiciones
 * del problema.
 */
public final class SchedulerException extends RuntimeException {

    private final String code;

    public SchedulerException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
