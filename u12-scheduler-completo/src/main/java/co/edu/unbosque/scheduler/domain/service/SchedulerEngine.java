package co.edu.unbosque.scheduler.domain.service;

import co.edu.unbosque.scheduler.domain.model.ProblemInstance;
import co.edu.unbosque.scheduler.domain.model.SchedulerReport;
import co.edu.unbosque.scheduler.shared.Result;

/**
 * Puerto de dominio para ejecutar una simulación de scheduling.
 */
public interface SchedulerEngine {

    Result<SchedulerReport, SchedulerException> solve(ProblemInstance instance);
}
