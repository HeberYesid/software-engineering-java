package co.edu.unbosque.scheduler.domain.model;

/**
 * Prioridad discreta del scheduler multinivel.
 *
 * <p>La convención del proyecto es {@code P1 = máxima prioridad} y
 * {@code P4 = mínima prioridad}.
 */
public enum PriorityLevel {
    P1,
    P2,
    P3,
    P4;

    public PriorityLevel higher() {
        return switch (this) {
            case P1 -> P1;
            case P2 -> P1;
            case P3 -> P2;
            case P4 -> P3;
        };
    }

    public PriorityLevel lower() {
        return switch (this) {
            case P1 -> P2;
            case P2 -> P3;
            case P3 -> P4;
            case P4 -> P4;
        };
    }
}
