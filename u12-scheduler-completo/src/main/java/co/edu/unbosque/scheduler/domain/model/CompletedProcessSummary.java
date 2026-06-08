package co.edu.unbosque.scheduler.domain.model;

/**
 * Resumen final de un proceso completado al terminar la simulación.
 *
 * @param processId identificador del proceso
 * @param initialPriority prioridad con la que fue admitido
 * @param finishTick tick de finalización
 * @param totalWaitingTicks espera total acumulada en estado ready
 * @param promotions número de promociones por aging
 * @param demotions número de degradaciones por consumo de quantum
 * @param starved indica si alguna espera superó el umbral de starvation
 */
public record CompletedProcessSummary(
        String processId,
        PriorityLevel initialPriority,
        int finishTick,
        int totalWaitingTicks,
        int promotions,
        int demotions,
        boolean starved
) {
}
