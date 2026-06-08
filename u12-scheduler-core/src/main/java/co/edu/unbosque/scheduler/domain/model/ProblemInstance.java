package co.edu.unbosque.scheduler.domain.model;

import java.util.List;
import java.util.Objects;

/**
 * Instancia completa del problema de scheduling.
 *
 * @param processes procesos a simular
 * @param config configuración del scheduler
 */
public record ProblemInstance(List<ProcessRequest> processes, SimulationConfig config) {

    public ProblemInstance {
        Objects.requireNonNull(processes, "processes");
        Objects.requireNonNull(config, "config");
        processes = List.copyOf(processes);
    }
}
