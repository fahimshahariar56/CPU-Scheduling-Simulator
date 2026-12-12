package com.cpuschsim.scheduler;

import com.cpuschsim.model.ProcessInput;
import com.cpuschsim.model.SimulationResult;

import java.util.Comparator;
import java.util.List;

/**
 * Shortest Job First (SJF) non-preemptive CPU scheduling algorithm.
 *
 * <p>Among all arrived processes in the ready pool, selects the process with the
 * smallest burst time. Ties are broken by earliest arrival time and then
 * original submission order.</p>
 */
public class SJFScheduler extends AbstractScheduler {

    private static final Comparator<ProcessInput> SJF_COMPARATOR =
            Comparator.comparingInt(ProcessInput::getBurstTime)
                    .thenComparing(BY_ARRIVAL_THEN_ORDER);

    @Override
    public String getName() {
        return "Shortest Job First (SJF - Non-preemptive)";
    }

    @Override
    public String getShortName() {
        return "SJF";
    }

    @Override
    public boolean isPreemptive() {
        return false;
    }

    @Override
    public SimulationResult schedule(List<ProcessInput> processes) {
        return runNonPreemptiveReadyPool(processes, SJF_COMPARATOR);
    }
}

