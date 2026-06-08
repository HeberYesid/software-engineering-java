package co.edu.unbosque.scheduler.infrastructure.application;

import co.edu.unbosque.scheduler.domain.model.ProblemInstance;
import co.edu.unbosque.scheduler.domain.model.SchedulerReport;
import co.edu.unbosque.scheduler.domain.service.SchedulerEngine;
import co.edu.unbosque.scheduler.infrastructure.io.JsonSchedulerReportWriter;
import co.edu.unbosque.scheduler.infrastructure.io.JsonSimulationRequestReader;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Caso de uso de infraestructura para ejecutar una simulación desde archivo.
 */
public final class SchedulerBatchApplication {

    private final SchedulerEngine schedulerEngine;
    private final JsonSimulationRequestReader reader;
    private final JsonSchedulerReportWriter writer;

    public SchedulerBatchApplication(
            SchedulerEngine schedulerEngine,
            JsonSimulationRequestReader reader,
            JsonSchedulerReportWriter writer
    ) {
        this.schedulerEngine = schedulerEngine;
        this.reader = reader;
        this.writer = writer;
    }

    public SchedulerReport run(Path input, Path output) throws IOException {
        ProblemInstance instance = reader.read(input);
        SchedulerReport report = schedulerEngine.solve(instance).getOrThrow();
        writer.write(output, report);
        return report;
    }
}
