package com.cpuschsim.scheduler;

import com.cpuschsim.model.ProcessInput;
import com.cpuschsim.model.SimulationResult;

import java.util.Comparator;
import java.util.List;

/**
 * Priority Scheduling (Non-preemptive) CPU scheduling algorithm.
 *
 * <p>Lower priority numbers indicate higher urgency (0 = highest priority).
 * Among all arrived processes, selects the process with the smallest priority
 * value, breaking ties by earliest arrival time and original submission order.</p>
 */
public class PriorityScheduler extends AbstractScheduler {

    private static final Comparator<ProcessInput> PRIORITY_COMPARATOR =
            Comparator.comparingInt(ProcessInput::getPriority)
                    .thenComparing(BY_ARRIVAL_THEN_ORDER);

    @Override
    public String getName() {
        return "Priority Scheduling (Non-preemptive)";
    }

    @Override
    public String getShortName() {
        return "Priority";
    }

    @Override
    public boolean isPreemptive() {
        return false;
    }

    @Override
    public SimulationResult schedule(List<ProcessInput> processes) {
        return runNonPreemptiveReadyPool(processes, PRIORITY_COMPARATOR);
    }
}

