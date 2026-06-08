package co.edu.unbosque.scheduler.domain.model;

/**
 * Throughput calculado para una ventana temporal del experimento.
 *
 * @param startTick inicio inclusivo de la ventana
 * @param endTick fin inclusivo de la ventana de análisis
 * @param completedProcesses procesos completados en la ventana
 * @param throughput procesos completados por tick de ventana
 */
public record ThroughputWindow(
        int startTick,
        int endTick,
        int completedProcesses,
        double throughput
) {
}
