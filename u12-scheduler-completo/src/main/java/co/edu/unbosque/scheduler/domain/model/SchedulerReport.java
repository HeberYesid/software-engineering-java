package co.edu.unbosque.scheduler.domain.model;

import java.util.List;

/**
 * Resultado completo de una ejecución del scheduler.
 *
 * @param timeline línea de tiempo de los despachos efectuados
 * @param completedProcesses resúmenes finales por proceso
 * @param metrics métricas agregadas de la simulación
 * @param throughputWindows throughput por ventana temporal
 */
public record SchedulerReport(
        List<SchedulingSlice> timeline,
        List<CompletedProcessSummary> completedProcesses,
        SchedulerMetrics metrics,
        List<ThroughputWindow> throughputWindows
) {
    public SchedulerReport {
        timeline = List.copyOf(timeline);
        completedProcesses = List.copyOf(completedProcesses);
        throughputWindows = List.copyOf(throughputWindows);
    }
}
