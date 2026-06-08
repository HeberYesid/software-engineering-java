package co.edu.unbosque.scheduler.benchmark;

import co.edu.unbosque.scheduler.domain.model.PriorityLevel;
import co.edu.unbosque.scheduler.domain.model.ProblemInstance;
import co.edu.unbosque.scheduler.domain.model.ProcessRequest;
import co.edu.unbosque.scheduler.domain.model.SimulationConfig;
import java.util.ArrayList;
import java.util.List;

final class BenchmarkFixtures {

    private BenchmarkFixtures() {
    }

    static ProblemInstance mixedArrivalWorkload(int size) {
        List<ProcessRequest> processes = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            PriorityLevel priority = switch (index % 4) {
                case 0 -> PriorityLevel.P1;
                case 1 -> PriorityLevel.P2;
                case 2 -> PriorityLevel.P3;
                default -> PriorityLevel.P4;
            };
            int arrival = index % 23;
            int burst = (index % 11) + 1;
            processes.add(new ProcessRequest("P" + index, priority, arrival, burst));
        }
        return new ProblemInstance(processes, new SimulationConfig(4, 64));
    }
}
