package co.edu.unbosque.scheduler.domain.model;

/**
 * Segmento de tiempo durante el cual un proceso ocupó CPU.
 *
 * @param processId proceso ejecutado
 * @param priorityAtDispatch prioridad efectiva al despacharse
 * @param startTick tick inicial inclusivo
 * @param endTick tick final exclusivo
 * @param executedTicks ticks consumidos en este turno
 */
public record SchedulingSlice(
        String processId,
        PriorityLevel priorityAtDispatch,
        int startTick,
        int endTick,
        int executedTicks
) {
}
