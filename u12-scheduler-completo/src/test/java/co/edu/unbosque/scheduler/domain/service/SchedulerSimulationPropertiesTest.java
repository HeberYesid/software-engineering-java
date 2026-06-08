package co.edu.unbosque.scheduler.domain.service;

import static org.assertj.core.api.Assertions.assertThat;

import co.edu.unbosque.scheduler.domain.model.PriorityLevel;
import co.edu.unbosque.scheduler.domain.model.ProcessRequest;
import co.edu.unbosque.scheduler.domain.model.ProblemInstance;
import co.edu.unbosque.scheduler.domain.model.SchedulerReport;
import co.edu.unbosque.scheduler.domain.model.SimulationConfig;
import java.util.ArrayList;
import java.util.List;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

class SchedulerSimulationPropertiesTest {

    private final SchedulerSimulationService service = new SchedulerSimulationService();

    @Property(tries = 80)
    void solve_completesAllProcesses_forRandomWorkloads(@ForAll("workloads") List<ProcessRequest> processes) {
        SchedulerReport report = service.solve(new ProblemInstance(processes, SimulationConfig.defaultConfig(4, 8))).getOrThrow();

        assertThat(report.metrics().completedProcesses()).isEqualTo(processes.size());
    }

    @Property(tries = 80)
    void solve_keepsWaitingTimesNonNegative(@ForAll("workloads") List<ProcessRequest> processes) {
        SchedulerReport report = service.solve(new ProblemInstance(processes, SimulationConfig.defaultConfig(4, 8))).getOrThrow();

        assertThat(report.completedProcesses()).allMatch(summary -> summary.totalWaitingTicks() >= 0);
    }

    @Property(tries = 80)
    void solve_generatesPositiveTotalTicks(@ForAll("workloads") List<ProcessRequest> processes) {
        SchedulerReport report = service.solve(new ProblemInstance(processes, SimulationConfig.defaultConfig(4, 8))).getOrThrow();

        assertThat(report.metrics().totalTicks()).isGreaterThan(0);
    }

    @Provide
    Arbitrary<List<ProcessRequest>> workloads() {
        Arbitrary<String> ids = Arbitraries.strings().withCharRange('A', 'Z').ofLength(4);
        Arbitrary<PriorityLevel> priorities = Arbitraries.of(PriorityLevel.values());
        Arbitrary<Integer> arrivals = Arbitraries.integers().between(0, 12);
        Arbitrary<Integer> bursts = Arbitraries.integers().between(1, 12);

        return Combinators.combine(ids, priorities, arrivals, bursts).as(ProcessRequest::new)
                .list().ofMinSize(1).ofMaxSize(8)
                .map(list -> {
                    List<ProcessRequest> unique = new ArrayList<>();
                    int index = 0;
                    for (ProcessRequest request : list) {
                        unique.add(new ProcessRequest(request.processId() + index, request.initialPriority(), request.arrivalTick(), request.burstTicks()));
                        index++;
                    }
                    return unique;
                });
    }
}
