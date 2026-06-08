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
import java.util.PriorityQueue;

/**
 * Servicio de dominio que simula un scheduler multinivel con aging.
 *
 * <p>Algoritmo: Multi-Level Feedback Queue dirigido por eventos. Los arribos y
 * promociones se gestionan con una {@link PriorityQueue}; las colas ready son
 * FIFO por prioridad. La selección del siguiente proceso es O(1) respecto al
 * número fijo de niveles, mientras que la gestión de eventos es O(log n).
 */
public final class SchedulerSimulationService implements SchedulerEngine {

    /**
     * Resuelve la simulación completa para la instancia dada.
     *
     * @param instance instancia no nula del problema
     * @return reporte de simulación o error de precondición
     */
    public Result<SchedulerReport, SchedulerException> solve(ProblemInstance instance) {
        SchedulerException validationError = validate(instance);
        if (validationError != null) {
            return Result.err(validationError);
        }

        return Result.ok(runSimulation(instance));
    }

    private SchedulerException validate(ProblemInstance instance) {
        if (instance == null) {
            return new SchedulerException("INVALID_INSTANCE", "Problem instance cannot be null");
        }
        if (instance.processes().isEmpty()) {
            return new SchedulerException("EMPTY_WORKLOAD", "At least one process is required");
        }
        for (ProcessRequest request : instance.processes()) {
            SchedulerException requestError = validateRequest(request);
            if (requestError != null) {
                return requestError;
            }
        }
        return null;
    }

    private SchedulerException validateRequest(ProcessRequest request) {
        if (request.processId().isBlank()) {
            return new SchedulerException("INVALID_ID", "Process id cannot be blank");
        }
        if (request.arrivalTick() < 0) {
            return new SchedulerException("INVALID_ARRIVAL", "Arrival tick cannot be negative");
        }
        if (request.burstTicks() <= 0) {
            return new SchedulerException("INVALID_BURST", "Burst must be positive");
        }
        return null;
    }

    private SchedulerReport runSimulation(ProblemInstance instance) {
        SimulationRuntime runtime = SimulationRuntime.bootstrap(instance);
        while (runtime.hasPendingProcesses()) {
            processDueEvents(runtime);
            ProcessState next = pollNextReadyProcess(runtime.readyQueues, runtime.processes);
            if (next == null) {
                runtime.advanceToNextEvent();
                continue;
            }
            executeTurn(runtime, next);
        }
        return runtime.toReport();
    }

    private void executeTurn(SimulationRuntime runtime, ProcessState process) {
        registerDispatch(runtime, process);
        PriorityLevel dispatchPriority = process.currentPriority;
        int executedTicks = Math.min(runtime.config.quantumTicks(), process.remainingTicks);
        process.remainingTicks -= executedTicks;

        runtime.timeline.add(new SchedulingSlice(
                process.request.processId(),
                dispatchPriority,
                runtime.currentTick,
                runtime.currentTick + executedTicks,
                executedTicks
        ));
        runtime.currentTick += executedTicks;

        processDueEvents(runtime);
        if (process.remainingTicks == 0) {
            completeProcess(runtime, process);
            return;
        }
        requeueProcess(runtime, process, dispatchPriority.lower(), dispatchPriority);
    }

    private void registerDispatch(SimulationRuntime runtime, ProcessState process) {
        int waitingTicks = runtime.currentTick - process.readySinceTick;
        process.totalWaitingTicks += waitingTicks;
        runtime.totalWaitingTicks += waitingTicks;
        if (waitingTicks > runtime.config.starvationThreshold(process.request.initialPriority()) && !process.starved) {
            process.starved = true;
            runtime.starvedProcesses++;
        }
        process.status = ProcessStatus.RUNNING;
        process.readyVersion++;
    }

    private void completeProcess(SimulationRuntime runtime, ProcessState process) {
        process.status = ProcessStatus.COMPLETED;
        runtime.completedCount++;
        runtime.completedProcesses.add(new CompletedProcessSummary(
                process.request.processId(),
                process.request.initialPriority(),
                runtime.currentTick,
                process.totalWaitingTicks,
                process.promotions,
                process.demotions,
                process.starved
        ));
        runtime.completionTicks.add(runtime.currentTick);
    }

    private void requeueProcess(
            SimulationRuntime runtime,
            ProcessState process,
            PriorityLevel nextPriority,
            PriorityLevel previousPriority
    ) {
        if (nextPriority != previousPriority) {
            process.demotions++;
        }
        process.readySinceTick = runtime.currentTick;
        enqueueReady(runtime, process, nextPriority, runtime.currentTick, true);
    }

    private void processDueEvents(SimulationRuntime runtime) {
        while (!runtime.events.isEmpty() && runtime.events.peek().tick() <= runtime.currentTick) {
            SchedulerEvent event = runtime.events.poll();
            ProcessState process = runtime.processes.get(event.processId());
            if (process == null) {
                continue;
            }
            if (event.type() == EventType.ARRIVAL) {
                admitProcess(runtime, process, event.tick());
            } else {
                promoteProcess(runtime, process, event);
            }
        }
    }

    private void admitProcess(SimulationRuntime runtime, ProcessState process, int tick) {
        if (process.status != ProcessStatus.NEW) {
            return;
        }
        process.readySinceTick = tick;
        enqueueReady(runtime, process, process.request.initialPriority(), tick, false);
    }

    private void promoteProcess(SimulationRuntime runtime, ProcessState process, SchedulerEvent event) {
        if (isStalePromotionEvent(process, event)) {
            return;
        }

        PriorityLevel promotedPriority = process.currentPriority.higher();
        if (promotedPriority == process.currentPriority) {
            return;
        }

        process.promotions++;
        enqueueReady(runtime, process, promotedPriority, event.tick(), true);
    }

    private boolean isStalePromotionEvent(ProcessState process, SchedulerEvent event) {
        return process.status != ProcessStatus.READY
                || process.readyVersion != event.version()
                || process.currentPriority != event.priority();
    }

    private ProcessState pollNextReadyProcess(
            EnumMap<PriorityLevel, ArrayDeque<QueueEntry>> readyQueues,
            Map<String, ProcessState> processes
    ) {
        for (PriorityLevel level : PriorityLevel.values()) {
            ProcessState process = pollValidEntry(readyQueues.get(level), processes);
            if (process != null) {
                return process;
            }
        }
        return null;
    }

    private ProcessState pollValidEntry(ArrayDeque<QueueEntry> queue, Map<String, ProcessState> processes) {
        while (!queue.isEmpty()) {
            QueueEntry entry = queue.pollFirst();
            ProcessState candidate = processes.get(entry.processId());
            if (candidate != null && candidate.status == ProcessStatus.READY
                    && candidate.readyVersion == entry.version()
                    && candidate.currentPriority == entry.priority()) {
                return candidate;
            }
        }
        return null;
    }

    private void enqueueReady(
            SimulationRuntime runtime,
            ProcessState process,
            PriorityLevel priority,
            int tick,
            boolean preserveReadySince
    ) {
        process.status = ProcessStatus.READY;
        process.currentPriority = priority;
        process.queueEnteredTick = tick;
        if (!preserveReadySince) {
            process.readySinceTick = tick;
        }
        process.readyVersion++;

        runtime.readyQueues.get(priority).offerLast(new QueueEntry(process.request.processId(), priority, process.readyVersion));
        schedulePromotion(runtime, process, priority, tick);
    }

    private void schedulePromotion(SimulationRuntime runtime, ProcessState process, PriorityLevel priority, int tick) {
        int promotionThreshold = runtime.config.promotionThreshold(priority);
        if (promotionThreshold == Integer.MAX_VALUE) {
            return;
        }
        runtime.events.add(SchedulerEvent.promotion(tick + promotionThreshold, process.request.processId(), priority, process.readyVersion));
    }

    private enum ProcessStatus {
        NEW,
        READY,
        RUNNING,
        COMPLETED
    }

    private enum EventType {
        ARRIVAL,
        PROMOTION
    }

    private record QueueEntry(String processId, PriorityLevel priority, int version) {
    }

    private record SchedulerEvent(int tick, EventType type, String processId, PriorityLevel priority, int version) {

        private static SchedulerEvent arrival(int tick, String processId) {
            return new SchedulerEvent(tick, EventType.ARRIVAL, processId, null, -1);
        }

        private static SchedulerEvent promotion(int tick, String processId, PriorityLevel priority, int version) {
            return new SchedulerEvent(tick, EventType.PROMOTION, processId, priority, version);
        }
    }

    private static final class ProcessState {
        private final ProcessRequest request;
        private ProcessStatus status;
        private PriorityLevel currentPriority;
        private int remainingTicks;
        private int readyVersion;
        private int readySinceTick;
        private int queueEnteredTick;
        private int totalWaitingTicks;
        private int promotions;
        private int demotions;
        private boolean starved;

        private ProcessState(ProcessRequest request) {
            this.request = request;
            this.status = ProcessStatus.NEW;
            this.currentPriority = request.initialPriority();
            this.remainingTicks = request.burstTicks();
            this.readyVersion = 0;
            this.readySinceTick = -1;
            this.queueEnteredTick = -1;
        }
    }

    private static final class SimulationRuntime {
        private final SimulationConfig config;
        private final Map<String, ProcessState> processes;
        private final EnumMap<PriorityLevel, ArrayDeque<QueueEntry>> readyQueues;
        private final PriorityQueue<SchedulerEvent> events;
        private final List<SchedulingSlice> timeline;
        private final List<CompletedProcessSummary> completedProcesses;
        private final List<Integer> completionTicks;
        private int currentTick;
        private long totalWaitingTicks;
        private int starvedProcesses;
        private int completedCount;

        private SimulationRuntime(
                SimulationConfig config,
                Map<String, ProcessState> processes,
                EnumMap<PriorityLevel, ArrayDeque<QueueEntry>> readyQueues,
                PriorityQueue<SchedulerEvent> events
        ) {
            this.config = config;
            this.processes = processes;
            this.readyQueues = readyQueues;
            this.events = events;
            this.timeline = new ArrayList<>();
            this.completedProcesses = new ArrayList<>();
            this.completionTicks = new ArrayList<>();
            this.currentTick = 0;
            this.totalWaitingTicks = 0L;
            this.starvedProcesses = 0;
            this.completedCount = 0;
        }

        private static SimulationRuntime bootstrap(ProblemInstance instance) {
            Map<String, ProcessState> processes = new HashMap<>();
            EnumMap<PriorityLevel, ArrayDeque<QueueEntry>> readyQueues = new EnumMap<>(PriorityLevel.class);
            for (PriorityLevel level : PriorityLevel.values()) {
                readyQueues.put(level, new ArrayDeque<>());
            }

            PriorityQueue<SchedulerEvent> events = new PriorityQueue<>(Comparator
                    .comparingInt(SchedulerEvent::tick)
                    .thenComparing(SchedulerEvent::type));

            for (ProcessRequest request : instance.processes()) {
                processes.put(request.processId(), new ProcessState(request));
                events.add(SchedulerEvent.arrival(request.arrivalTick(), request.processId()));
            }
            return new SimulationRuntime(instance.config(), processes, readyQueues, events);
        }

        private boolean hasPendingProcesses() {
            return completedCount < processes.size();
        }

        private void advanceToNextEvent() {
            SchedulerEvent nextEvent = events.peek();
            if (nextEvent != null) {
                currentTick = Math.max(currentTick, nextEvent.tick());
            }
        }

        private SchedulerReport toReport() {
            int totalTicks = currentTick;
            int admittedProcesses = processes.size();
            double globalThroughput = completedCount == 0 || totalTicks == 0
                    ? 0.0d
                    : (double) completedCount / totalTicks;
            double averageWaitingTime = completedCount == 0
                    ? 0.0d
                    : (double) totalWaitingTicks / completedCount;
            double starvationRate = admittedProcesses == 0
                    ? 0.0d
                    : (double) starvedProcesses / admittedProcesses;

            SchedulerMetrics metrics = new SchedulerMetrics(
                    admittedProcesses,
                    completedCount,
                    totalTicks,
                    globalThroughput,
                    averageWaitingTime,
                    starvationRate
            );
            return new SchedulerReport(
                    timeline,
                    completedProcesses,
                    metrics,
                    buildThroughputWindows(totalTicks, completionTicks, config.throughputWindowTicks())
            );
        }

        private List<ThroughputWindow> buildThroughputWindows(int totalTicks, List<Integer> completionTicks, int windowSize) {
            List<ThroughputWindow> windows = new ArrayList<>();
            for (int start = 0; start < totalTicks; start += windowSize) {
                int end = Math.min(start + windowSize, totalTicks);
                int completedInWindow = countCompletionsInWindow(completionTicks, start, end);
                windows.add(new ThroughputWindow(
                        start,
                        end,
                        completedInWindow,
                        (double) completedInWindow / Math.max(1, end - start)
                ));
            }
            return windows;
        }

        private int countCompletionsInWindow(List<Integer> completionTicks, int start, int end) {
            int completedInWindow = 0;
            for (Integer completionTick : completionTicks) {
                if (completionTick > start && completionTick <= end) {
                    completedInWindow++;
                }
            }
            return completedInWindow;
        }
    }
}
