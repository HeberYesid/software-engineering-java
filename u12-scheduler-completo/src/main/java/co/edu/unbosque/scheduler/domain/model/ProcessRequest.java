package co.edu.unbosque.scheduler.domain.model;

import java.util.Objects;

/**
 * Solicitud de ejecución de un proceso dentro del simulador.
 *
 * @param processId identificador único del proceso
 * @param initialPriority prioridad inicial del proceso
 * @param arrivalTick tick en el que el proceso entra al sistema
 * @param burstTicks trabajo total requerido en ticks
 */
public record ProcessRequest(String processId, PriorityLevel initialPriority, int arrivalTick, int burstTicks) {

    public ProcessRequest {
        Objects.requireNonNull(processId, "processId");
        Objects.requireNonNull(initialPriority, "initialPriority");
    }
}
