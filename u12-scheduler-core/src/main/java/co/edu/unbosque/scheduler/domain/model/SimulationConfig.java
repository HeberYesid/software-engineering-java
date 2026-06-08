package co.edu.unbosque.scheduler.domain.model;

/**
 * Configuración operativa del scheduler.
 *
 * <p>Centraliza el quantum y las reglas numéricas del laboratorio para evitar
 * magic numbers dispersos.
 */
public final class SimulationConfig {

    private static final int STARVATION_MULTIPLIER_P1 = 1;
    private static final int STARVATION_MULTIPLIER_P2 = 2;
    private static final int STARVATION_MULTIPLIER_P3 = 3;
    private static final int STARVATION_MULTIPLIER_P4 = 4;

    private static final int PROMOTION_MULTIPLIER_P2 = 1;
    private static final int PROMOTION_MULTIPLIER_P3 = 2;
    private static final int PROMOTION_MULTIPLIER_P4 = 3;

    private final int quantumTicks;
    private final int throughputWindowTicks;

    public SimulationConfig(int quantumTicks, int throughputWindowTicks) {
        if (quantumTicks <= 0) {
            throw new IllegalArgumentException("quantumTicks must be positive");
        }
        if (throughputWindowTicks <= 0) {
            throw new IllegalArgumentException("throughputWindowTicks must be positive");
        }
        this.quantumTicks = quantumTicks;
        this.throughputWindowTicks = throughputWindowTicks;
    }

    public static SimulationConfig defaultConfig(int quantumTicks, int throughputWindowTicks) {
        return new SimulationConfig(quantumTicks, throughputWindowTicks);
    }

    public int quantumTicks() {
        return quantumTicks;
    }

    public int throughputWindowTicks() {
        return throughputWindowTicks;
    }

    public int promotionThreshold(PriorityLevel currentPriority) {
        return switch (currentPriority) {
            case P1 -> Integer.MAX_VALUE;
            case P2 -> quantumTicks * PROMOTION_MULTIPLIER_P2;
            case P3 -> quantumTicks * PROMOTION_MULTIPLIER_P3;
            case P4 -> quantumTicks * PROMOTION_MULTIPLIER_P4;
        };
    }

    public int starvationThreshold(PriorityLevel initialPriority) {
        return switch (initialPriority) {
            case P1 -> quantumTicks * STARVATION_MULTIPLIER_P1;
            case P2 -> quantumTicks * STARVATION_MULTIPLIER_P2;
            case P3 -> quantumTicks * STARVATION_MULTIPLIER_P3;
            case P4 -> quantumTicks * STARVATION_MULTIPLIER_P4;
        };
    }
}
