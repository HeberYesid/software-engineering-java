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
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Baseline con prioridades y FIFO, pero sin promotions por aging.
 */
public final class PriorityWithoutAgingSchedulerService implements SchedulerEngine {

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
        EnumMap<PriorityLevel, ArrayDeque<BaselineState>> readyQueues = new EnumMap<>(PriorityLevel.class);
        for (PriorityLevel level : PriorityLevel.values()) {
            readyQueues.put(level, new ArrayDeque<>());
        }
        for (ProcessRequest request : arrivals) {
            states.put(request.processId(), new BaselineState(request));
        }

        List<SchedulingSlice> timeline = new ArrayList<>();
        List<CompletedProcessSummary> completed = new ArrayList<>();
        List<Integer> completionTicks = new ArrayList<>();

        int admittedIndex = 0;
        int currentTick = 0;
        int completedCount = 0;
        long totalWaiting = 0L;
        int starvedCount = 0;

        while (completedCount < arrivals.size()) {
            admittedIndex = admit(arrivals, states, readyQueues, admittedIndex, currentTick);
            BaselineState state = pollNext(readyQueues);
            if (state == null) {
                currentTick = arrivals.get(admittedIndex).arrivalTick();
                continue;
            }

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
                    state.currentPriority,
                    currentTick,
                    currentTick + executedTicks,
                    executedTicks
            ));
            state.remainingTicks -= executedTicks;
            currentTick += executedTicks;
            admittedIndex = admit(arrivals, states, readyQueues, admittedIndex, currentTick);

            if (state.remainingTicks == 0) {
                completedCount++;
                completed.add(new CompletedProcessSummary(
                        state.request.processId(),
                        state.request.initialPriority(),
                        currentTick,
                        state.totalWaitingTicks,
                        0,
                        state.demotions,
                        state.starved
                ));
                completionTicks.add(currentTick);
            } else {
                PriorityLevel degraded = state.currentPriority.lower();
                if (degraded != state.currentPriority) {
                    state.demotions++;
                }
                state.currentPriority = degraded;
                state.readySinceTick = currentTick;
                readyQueues.get(state.currentPriority).offerLast(state);
            }
        }

        int admitted = instance.processes().size();
        double globalThroughput = (double) completed.size() / currentTick;
        double averageWaiting = (double) totalWaiting / completed.size();
        double starvationRate = (double) starvedCount / admitted;
        return new SchedulerReport(
                timeline,
                completed,
                new SchedulerMetrics(admitted, completed.size(), currentTick, globalThroughput, averageWaiting, starvationRate),
                windowedThroughput(completionTicks, currentTick, config.throughputWindowTicks())
        );
    }

    private int admit(
            List<ProcessRequest> arrivals,
            Map<String, BaselineState> states,
            EnumMap<PriorityLevel, ArrayDeque<BaselineState>> readyQueues,
            int admittedIndex,
            int currentTick
    ) {
        while (admittedIndex < arrivals.size() && arrivals.get(admittedIndex).arrivalTick() <= currentTick) {
            ProcessRequest request = arrivals.get(admittedIndex);
            BaselineState state = states.get(request.processId());
            state.readySinceTick = request.arrivalTick();
            state.currentPriority = request.initialPriority();
            readyQueues.get(state.currentPriority).offerLast(state);
            admittedIndex++;
        }
        return admittedIndex;
    }

    private BaselineState pollNext(EnumMap<PriorityLevel, ArrayDeque<BaselineState>> readyQueues) {
        for (PriorityLevel level : PriorityLevel.values()) {
            BaselineState state = readyQueues.get(level).pollFirst();
            if (state != null) {
                return state;
            }
        }
        return null;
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
        private PriorityLevel currentPriority;
        private int remainingTicks;
        private int readySinceTick;
        private int totalWaitingTicks;
        private int demotions;
        private boolean starved;

        private BaselineState(ProcessRequest request) {
            this.request = request;
            this.currentPriority = request.initialPriority();
            this.remainingTicks = request.burstTicks();
            this.readySinceTick = 0;
            this.totalWaitingTicks = 0;
            this.demotions = 0;
            this.starved = false;
        }
    }
}
