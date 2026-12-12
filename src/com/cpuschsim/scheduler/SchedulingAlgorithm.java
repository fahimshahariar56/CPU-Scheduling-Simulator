package com.cpuschsim.scheduler;

import com.cpuschsim.model.ProcessInput;
import com.cpuschsim.model.SimulationResult;

import java.util.List;

/**
 * Contract for all CPU scheduling algorithm implementations.
 */
public interface SchedulingAlgorithm {

    /**
     * Full descriptive name of the algorithm.
     */
    String getName();

    /**
     * Compact label for charts and comparison tables.
     */
    String getShortName();

    /**
     * Whether this algorithm can preempt a running process before completion.
     */
    boolean isPreemptive();

    /**
     * Schedules the supplied processes and returns computed metrics and Gantt timeline.
     *
     * @param processes non-empty list of valid processes
     * @return immutable SimulationResult
     */
    SimulationResult schedule(List<ProcessInput> processes);
}

