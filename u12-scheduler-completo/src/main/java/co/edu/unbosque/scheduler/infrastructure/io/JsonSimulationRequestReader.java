package co.edu.unbosque.scheduler.infrastructure.io;

import co.edu.unbosque.scheduler.domain.model.PriorityLevel;
import co.edu.unbosque.scheduler.domain.model.ProblemInstance;
import co.edu.unbosque.scheduler.domain.model.ProcessRequest;
import co.edu.unbosque.scheduler.domain.model.SimulationConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Lee una instancia de simulación desde un archivo JSON.
 */
public final class JsonSimulationRequestReader {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public ProblemInstance read(Path path) throws IOException {
        SimulationPayload payload = objectMapper.readValue(path.toFile(), SimulationPayload.class);
        List<ProcessRequest> processes = payload.processes().stream()
                .map(process -> new ProcessRequest(
                        process.processId(),
                        PriorityLevel.valueOf(process.initialPriority()),
                        process.arrivalTick(),
                        process.burstTicks()))
                .toList();
        return new ProblemInstance(processes, new SimulationConfig(payload.quantumTicks(), payload.throughputWindowTicks()));
    }

    private record SimulationPayload(int quantumTicks, int throughputWindowTicks, List<ProcessPayload> processes) {
    }

    private record ProcessPayload(String processId, String initialPriority, int arrivalTick, int burstTicks) {
    }
}
