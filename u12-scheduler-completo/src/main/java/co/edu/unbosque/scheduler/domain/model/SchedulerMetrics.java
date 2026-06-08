package co.edu.unbosque.scheduler.domain.model;

/**
 * Métricas agregadas producidas por la simulación del scheduler.
 *
 * @param admittedProcesses procesos admitidos
 * @param completedProcesses procesos completados
 * @param totalTicks ticks totales consumidos por la simulación
 * @param globalThroughput procesos completados por tick total
 * @param averageWaitingTime espera promedio acumulada
 * @param starvationRate proporción de procesos que superaron su umbral de espera
 */
public record SchedulerMetrics(
        int admittedProcesses,
        int completedProcesses,
        int totalTicks,
        double globalThroughput,
        double averageWaitingTime,
        double starvationRate
) {
}
