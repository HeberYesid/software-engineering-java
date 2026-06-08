package co.edu.unbosque.scheduler.benchmark;

import co.edu.unbosque.scheduler.domain.model.ProblemInstance;
import co.edu.unbosque.scheduler.domain.service.GlobalFifoSchedulerService;
import co.edu.unbosque.scheduler.domain.service.PriorityWithoutAgingSchedulerService;
import co.edu.unbosque.scheduler.domain.service.SchedulerSimulationService;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

@State(Scope.Benchmark)
public class SchedulerBenchmark {

    @Param({"1000", "10000", "50000", "100000"})
    public int n;

    private ProblemInstance workload;
    private SchedulerSimulationService mainScheduler;
    private GlobalFifoSchedulerService fifoScheduler;
    private PriorityWithoutAgingSchedulerService priorityScheduler;

    @Setup(Level.Trial)
    public void setup() {
        workload = BenchmarkFixtures.mixedArrivalWorkload(n);
        mainScheduler = new SchedulerSimulationService();
        fifoScheduler = new GlobalFifoSchedulerService();
        priorityScheduler = new PriorityWithoutAgingSchedulerService();
    }

    @Benchmark
    public Object mainAlgorithm() {
        return mainScheduler.solve(workload).getOrThrow();
    }

    @Benchmark
    public Object baselineFifo() {
        return fifoScheduler.solve(workload).getOrThrow();
    }

    @Benchmark
    public Object baselinePriorityWithoutAging() {
        return priorityScheduler.solve(workload).getOrThrow();
    }
}
