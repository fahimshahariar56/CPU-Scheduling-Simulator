package com.cpuschsim.service;

import com.cpuschsim.model.SimulationResult;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Holds side-by-side results of running all four scheduling algorithms on the same workload.
 */
public final class ComparisonReport {

    private final List<SimulationResult> results;
    private final Map<String, String> shortNamesByAlgorithm;

    public ComparisonReport(List<SimulationResult> results, Map<String, String> shortNamesByAlgorithm) {
        this.results = Collections.unmodifiableList(results);
        this.shortNamesByAlgorithm = Collections.unmodifiableMap(shortNamesByAlgorithm);
    }

    public List<SimulationResult> getResults() {
        return results;
    }

    public String getShortName(SimulationResult result) {
        return shortNamesByAlgorithm.getOrDefault(result.getAlgorithmName(), result.getAlgorithmName());
    }

    /**
     * Returns the simulation result achieving the lowest average waiting time.
     */
    public SimulationResult getBestByWaitingTime() {
        return results.stream()
                .min(Comparator.comparingDouble(SimulationResult::getAverageWaitingTime))
                .orElseThrow();
    }

    /**
     * Returns the simulation result achieving the lowest average turnaround time.
     */
    public SimulationResult getBestByTurnaroundTime() {
        return results.stream()
                .min(Comparator.comparingDouble(SimulationResult::getAverageTurnaroundTime))
                .orElseThrow();
    }
}

