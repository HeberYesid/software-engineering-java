package co.edu.unbosque.scheduler.infrastructure.io;

import co.edu.unbosque.scheduler.domain.model.SchedulerReport;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Persiste el resultado de una simulación como JSON legible.
 */
public final class JsonSchedulerReportWriter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void write(Path output, SchedulerReport report) throws IOException {
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(output.toFile(), report);
    }
}
