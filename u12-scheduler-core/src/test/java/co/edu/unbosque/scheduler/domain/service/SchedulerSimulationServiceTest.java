package co.edu.unbosque.scheduler.domain.service;

import static org.assertj.core.api.Assertions.assertThat;

import co.edu.unbosque.scheduler.domain.model.PriorityLevel;
import co.edu.unbosque.scheduler.domain.model.ProcessRequest;
import co.edu.unbosque.scheduler.domain.model.ProblemInstance;
import co.edu.unbosque.scheduler.domain.model.SchedulerMetrics;
import co.edu.unbosque.scheduler.domain.model.SchedulerReport;
import co.edu.unbosque.scheduler.domain.model.SchedulingSlice;
import co.edu.unbosque.scheduler.domain.model.SimulationConfig;
import co.edu.unbosque.scheduler.shared.Result;
import java.util.List;
import org.junit.jupiter.api.Test;

class SchedulerSimulationServiceTest {

    private final SchedulerSimulationService service = new SchedulerSimulationService();
    private final SimulationConfig config = SimulationConfig.defaultConfig(4, 8);

    @Test
    void solve_returnsErrWhenInstanceIsNull() {
        Result<SchedulerReport, SchedulerException> result = service.solve(null);

        assertThat(result.isErr()).isTrue();
    }

    @Test
    void solve_returnsErrWhenThereAreNoProcesses() {
        Result<SchedulerReport, SchedulerException> result = service.solve(new ProblemInstance(List.of(), config));

        assertThat(result.isErr()).isTrue();
    }

    @Test
    void solve_completesSingleProcess() {
        SchedulerReport report = solve(List.of(new ProcessRequest("P1", PriorityLevel.P1, 0, 3)));

        assertThat(report.metrics().completedProcesses()).isEqualTo(1);
        assertThat(report.timeline()).extracting(SchedulingSlice::processId).containsExactly("P1");
    }

    @Test
    void solve_prioritizesHigherPriorityQueuesFirst() {
        SchedulerReport report = solve(List.of(
                new ProcessRequest("LOW", PriorityLevel.P4, 0, 2),
                new ProcessRequest("HIGH", PriorityLevel.P1, 0, 2)
        ));

        assertThat(report.timeline().get(0).processId()).isEqualTo("HIGH");
    }

    @Test
    void solve_preservesFifoInsideSameQueue() {
        SchedulerReport report = solve(List.of(
                new ProcessRequest("A", PriorityLevel.P2, 0, 2),
                new ProcessRequest("B", PriorityLevel.P2, 0, 2)
        ));

        assertThat(report.timeline()).extracting(SchedulingSlice::processId).containsExactly("A", "B");
    }

    @Test
    void solve_demotesProcessWhenQuantumIsConsumed() {
        SchedulerReport report = solve(List.of(new ProcessRequest("CPU", PriorityLevel.P1, 0, 9)));

        assertThat(report.completedProcesses().get(0).demotions()).isGreaterThan(0);
    }

    @Test
    void solve_promotesWaitingProcessThroughAging() {
        SchedulerReport report = solve(List.of(
                new ProcessRequest("LONG", PriorityLevel.P1, 0, 20),
                new ProcessRequest("WAITING", PriorityLevel.P4, 0, 2)
        ));

        assertThat(report.completedProcesses().stream().filter(summary -> summary.processId().equals("WAITING")).findFirst().orElseThrow().promotions())
                .isGreaterThan(0);
    }

    @Test
    void solve_supportsMixedArrivals() {
        SchedulerReport report = solve(List.of(
                new ProcessRequest("BOOT", PriorityLevel.P2, 0, 3),
                new ProcessRequest("LATE", PriorityLevel.P1, 5, 2)
        ));

        assertThat(report.timeline()).extracting(SchedulingSlice::processId).contains("BOOT", "LATE");
        assertThat(report.metrics().admittedProcesses()).isEqualTo(2);
    }

    @Test
    void solve_tracksStarvationWhenThresholdIsExceeded() {
        SchedulerReport report = solve(List.of(
                new ProcessRequest("DOMINANT-1", PriorityLevel.P1, 0, 20),
                new ProcessRequest("DOMINANT-2", PriorityLevel.P1, 0, 20),
                new ProcessRequest("LOW", PriorityLevel.P4, 0, 1)
        ));

        assertThat(report.metrics().starvationRate()).isGreaterThan(0.0d);
    }

    @Test
    void solve_calculatesWindowThroughput() {
        SchedulerReport report = solve(List.of(
                new ProcessRequest("A", PriorityLevel.P1, 0, 2),
                new ProcessRequest("B", PriorityLevel.P1, 0, 2),
                new ProcessRequest("C", PriorityLevel.P1, 0, 2)
        ));

        assertThat(report.throughputWindows()).isNotEmpty();
    }

    @Test
    void solve_neverProducesNegativeWaitingTime() {
        SchedulerReport report = solve(List.of(
                new ProcessRequest("A", PriorityLevel.P3, 0, 3),
                new ProcessRequest("B", PriorityLevel.P2, 1, 4)
        ));

        assertThat(report.completedProcesses()).allMatch(summary -> summary.totalWaitingTicks() >= 0);
    }

    @Test
    void solve_metricsAreConsistent() {
        SchedulerReport report = solve(List.of(
                new ProcessRequest("A", PriorityLevel.P1, 0, 2),
                new ProcessRequest("B", PriorityLevel.P4, 3, 6)
        ));

        SchedulerMetrics metrics = report.metrics();
        assertThat(metrics.completedProcesses()).isEqualTo(metrics.admittedProcesses());
        assertThat(metrics.globalThroughput()).isGreaterThan(0.0d);
        assertThat(metrics.averageWaitingTime()).isGreaterThanOrEqualTo(0.0d);
    }

    private SchedulerReport solve(List<ProcessRequest> processes) {
        return service.solve(new ProblemInstance(processes, config)).getOrThrow();
    }
}
