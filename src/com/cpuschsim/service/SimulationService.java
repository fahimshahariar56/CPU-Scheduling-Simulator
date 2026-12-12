package com.cpuschsim.service;

import com.cpuschsim.model.ProcessInput;
import com.cpuschsim.model.SimulationResult;
import com.cpuschsim.scheduler.FCFSScheduler;
import com.cpuschsim.scheduler.PriorityScheduler;
import com.cpuschsim.scheduler.RoundRobinScheduler;
import com.cpuschsim.scheduler.SJFScheduler;
import com.cpuschsim.scheduler.SchedulingAlgorithm;
import com.cpuschsim.validation.ProcessValidator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Application service coordinating single-algorithm execution and
 * four-way algorithm comparison.
 */
public class SimulationService {

    /**
     * Supported CPU scheduling algorithm selections.
     */
    public enum AlgorithmType {
        FCFS("FCFS (Non-preemptive)"),
        SJF("SJF (Non-preemptive)"),
        PRIORITY("Priority (Non-preemptive)"),
        ROUND_ROBIN("Round Robin (Preemptive)");

        private final String displayName;

        AlgorithmType(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    /**
     * Runs the chosen scheduling algorithm on the given process list.
     */
    public SimulationResult runSingle(
            AlgorithmType type,
            List<ProcessInput> processes,
            int timeQuantum) {
        ProcessValidator.validateProcessList(processes);
        SchedulingAlgorithm scheduler = createScheduler(type, timeQuantum);
        return scheduler.schedule(processes);
    }

    /**
     * Executes all four scheduling algorithms on the same process list for comparison.
     */
    public ComparisonReport compareAll(List<ProcessInput> processes, int timeQuantum) {
        ProcessValidator.validateProcessList(processes);
        List<SchedulingAlgorithm> algorithms = List.of(
                new FCFSScheduler(),
                new SJFScheduler(),
                new PriorityScheduler(),
                new RoundRobinScheduler(timeQuantum)
        );

        List<SimulationResult> results = new ArrayList<>(algorithms.size());
        Map<String, String> shortNames = new LinkedHashMap<>();
        for (SchedulingAlgorithm algorithm : algorithms) {
            SimulationResult result = algorithm.schedule(processes);
            results.add(result);
            shortNames.put(result.getAlgorithmName(), algorithm.getShortName());
        }
        return new ComparisonReport(results, shortNames);
    }

    private SchedulingAlgorithm createScheduler(AlgorithmType type, int timeQuantum) {
        if (type == null) {
            throw new IllegalArgumentException("Algorithm type must not be null.");
        }
        return switch (type) {
            case FCFS -> new FCFSScheduler();
            case SJF -> new SJFScheduler();
            case PRIORITY -> new PriorityScheduler();
            case ROUND_ROBIN -> new RoundRobinScheduler(timeQuantum);
        };
    }
}

