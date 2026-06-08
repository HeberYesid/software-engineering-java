package co.edu.unbosque.scheduler.domain.service;

import co.edu.unbosque.scheduler.domain.model.CompletedProcessSummary;
import co.edu.unbosque.scheduler.domain.model.PriorityLevel;
import co.edu.unbosque.scheduler.domain.model.ProblemInstance;
import co.edu.unbosque.scheduler.domain.model.ProcessRequest;
import co.edu.unbosque.scheduler.domain.model.SchedulerMetrics;
import co.edu.unbosque.scheduler.domain.model.SchedulerReport;
import co.edu.unbosque.scheduler.domain.model.SchedulingSlice;
import co.edu.unbosque.scheduler.domain.model.SimulationConfig;
import co.edu.unbosque.scheduler.domain.model.ThroughputWindow;
import co.edu.unbosque.scheduler.shared.Result;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Baseline con una sola cola FIFO global y sin prioridades.
 */
public final class GlobalFifoSchedulerService implements SchedulerEngine {

    @Override
    public Result<SchedulerReport, SchedulerException> solve(ProblemInstance instance) {
        SchedulerSimulationService validator = new SchedulerSimulationService();
        Result<SchedulerReport, SchedulerException> validation = validator.solve(instance);
        if (validation.isErr()) {
            return Result.err(validation.errorOrNull());
        }
        return Result.ok(run(instance));
    }

    private SchedulerReport run(ProblemInstance instance) {
        SimulationConfig config = instance.config();
        List<ProcessRequest> arrivals = new ArrayList<>(instance.processes());
        arrivals.sort(Comparator.comparingInt(ProcessRequest::arrivalTick));

        Map<String, BaselineState> states = new HashMap<>();
        for (ProcessRequest request : arrivals) {
            states.put(request.processId(), new BaselineState(request));
        }

        ArrayDeque<BaselineState> queue = new ArrayDeque<>();
        List<SchedulingSlice> timeline = new ArrayList<>();
        List<CompletedProcessSummary> completed = new ArrayList<>();
        List<Integer> completionTicks = new ArrayList<>();

        int admittedIndex = 0;
        int currentTick = 0;
        int completedCount = 0;
        long totalWaiting = 0L;
        int starvedCount = 0;

        while (completedCount < arrivals.size()) {
            admittedIndex = admit(arrivals, states, queue, admittedIndex, currentTick);
            if (queue.isEmpty()) {
                currentTick = arrivals.get(admittedIndex).arrivalTick();
                continue;
            }

            BaselineState state = queue.pollFirst();
            int waitingTicks = currentTick - state.readySinceTick;
            state.totalWaitingTicks += waitingTicks;
            totalWaiting += waitingTicks;
            if (!state.starved && waitingTicks > config.starvationThreshold(state.request.initialPriority())) {
                state.starved = true;
                starvedCount++;
            }

            int executedTicks = Math.min(config.quantumTicks(), state.remainingTicks);
            timeline.add(new SchedulingSlice(
                    state.request.processId(),
                    state.request.initialPriority(),
                    currentTick,
                    currentTick + executedTicks,
                    executedTicks
            ));
            state.remainingTicks -= executedTicks;
            currentTick += executedTicks;
            admittedIndex = admit(arrivals, states, queue, admittedIndex, currentTick);

            if (state.remainingTicks == 0) {
                completedCount++;
                completed.add(new CompletedProcessSummary(
                        state.request.processId(),
                        state.request.initialPriority(),
                        currentTick,
                        state.totalWaitingTicks,
                        0,
                        0,
                        state.starved
                ));
                completionTicks.add(currentTick);
            } else {
                state.readySinceTick = currentTick;
                queue.offerLast(state);
            }
        }

        return buildReport(instance, timeline, completed, completionTicks, totalWaiting, starvedCount, currentTick);
    }

    private int admit(
            List<ProcessRequest> arrivals,
            Map<String, BaselineState> states,
            ArrayDeque<BaselineState> queue,
            int admittedIndex,
            int currentTick
    ) {
        while (admittedIndex < arrivals.size() && arrivals.get(admittedIndex).arrivalTick() <= currentTick) {
            ProcessRequest request = arrivals.get(admittedIndex);
            BaselineState state = states.get(request.processId());
            state.readySinceTick = request.arrivalTick();
            queue.offerLast(state);
            admittedIndex++;
        }
        return admittedIndex;
    }

    private SchedulerReport buildReport(
            ProblemInstance instance,
            List<SchedulingSlice> timeline,
            List<CompletedProcessSummary> completed,
            List<Integer> completionTicks,
            long totalWaiting,
            int starvedCount,
            int totalTicks
    ) {
        int admitted = instance.processes().size();
        int completedCount = completed.size();
        double globalThroughput = (double) completedCount / totalTicks;
        double averageWaiting = (double) totalWaiting / completedCount;
        double starvationRate = (double) starvedCount / admitted;

        return new SchedulerReport(
                timeline,
                completed,
                new SchedulerMetrics(admitted, completedCount, totalTicks, globalThroughput, averageWaiting, starvationRate),
                windowedThroughput(completionTicks, totalTicks, instance.config().throughputWindowTicks())
        );
    }

    private List<ThroughputWindow> windowedThroughput(List<Integer> completionTicks, int totalTicks, int window) {
        List<ThroughputWindow> windows = new ArrayList<>();
        for (int start = 0; start < totalTicks; start += window) {
            int end = Math.min(start + window, totalTicks);
            int count = 0;
            for (Integer completionTick : completionTicks) {
                if (completionTick > start && completionTick <= end) {
                    count++;
                }
            }
            windows.add(new ThroughputWindow(start, end, count, (double) count / Math.max(1, end - start)));
        }
        return windows;
    }

    private static final class BaselineState {
        private final ProcessRequest request;
        private int remainingTicks;
        private int readySinceTick;
        private int totalWaitingTicks;
        private boolean starved;

        private BaselineState(ProcessRequest request) {
            this.request = request;
            this.remainingTicks = request.burstTicks();
            this.readySinceTick = 0;
            this.totalWaitingTicks = 0;
            this.starved = false;
        }
    }
}
