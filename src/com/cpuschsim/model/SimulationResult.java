package com.cpuschsim.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Aggregated output of running a CPU scheduling algorithm on a process set.
 */
public final class SimulationResult {

    private final String algorithmName;
    private final Integer timeQuantum;
    private final List<ProcessResult> processResults;
    private final List<GanttSlice> ganttSlices;
    private final double averageTurnaroundTime;
    private final double averageWaitingTime;
    private final double averageResponseTime;
    private final int totalTime;
    private final int totalBurstTime;
    private final int totalIdleTime;
    private final double cpuUtilization;
    private final double throughput;

    /**
     * Constructs a SimulationResult and calculates aggregate averages, utilization, and throughput.
     *
     * @param algorithmName  display name of the scheduling algorithm
     * @param timeQuantum    time quantum if Round Robin, otherwise null
     * @param processResults per-process computed results
     * @param ganttSlices    ordered timeline slices starting from t = 0
     */
    public SimulationResult(
            String algorithmName,
            Integer timeQuantum,
            List<ProcessResult> processResults,
            List<GanttSlice> ganttSlices) {
        if (algorithmName == null || algorithmName.isBlank()) {
            throw new IllegalArgumentException("Algorithm name must not be blank.");
        }
        if (processResults == null || processResults.isEmpty()) {
            throw new IllegalArgumentException("Process results must not be empty.");
        }
        if (ganttSlices == null || ganttSlices.isEmpty()) {
            throw new IllegalArgumentException("Gantt slices must not be empty.");
        }

        this.algorithmName = algorithmName;
        this.timeQuantum = timeQuantum;

        List<ProcessResult> orderedResults = new ArrayList<>(processResults);
        orderedResults.sort(Comparator.comparingInt(ProcessResult::getInputOrder));
        this.processResults = Collections.unmodifiableList(orderedResults);

        this.ganttSlices = Collections.unmodifiableList(new ArrayList<>(ganttSlices));

        double sumTat = 0;
        double sumWt = 0;
        double sumRt = 0;
        int burstSum = 0;
        int maxCt = 0;
        for (ProcessResult pr : this.processResults) {
            sumTat += pr.getTurnaroundTime();
            sumWt += pr.getWaitingTime();
            sumRt += pr.getResponseTime();
            burstSum += pr.getBurstTime();
            if (pr.getCompletionTime() > maxCt) {
                maxCt = pr.getCompletionTime();
            }
        }

        int idleSum = 0;
        for (GanttSlice slice : this.ganttSlices) {
            if (slice.isIdle()) {
                idleSum += slice.getDuration();
            }
        }

        int count = this.processResults.size();
        this.averageTurnaroundTime = sumTat / count;
        this.averageWaitingTime = sumWt / count;
        this.averageResponseTime = sumRt / count;
        this.totalTime = maxCt;
        this.totalBurstTime = burstSum;
        this.totalIdleTime = idleSum;
        this.cpuUtilization = maxCt > 0 ? (burstSum * 100.0) / maxCt : 0.0;
        this.throughput = maxCt > 0 ? (double) count / maxCt : 0.0;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public Integer getTimeQuantum() {
        return timeQuantum;
    }

    public List<ProcessResult> getProcessResults() {
        return processResults;
    }

    public List<GanttSlice> getGanttSlices() {
        return ganttSlices;
    }

    public double getAverageTurnaroundTime() {
        return averageTurnaroundTime;
    }

    public double getAverageWaitingTime() {
        return averageWaitingTime;
    }

    public double getAverageResponseTime() {
        return averageResponseTime;
    }

    public int getTotalTime() {
        return totalTime;
    }

    public int getTotalBurstTime() {
        return totalBurstTime;
    }

    public int getTotalIdleTime() {
        return totalIdleTime;
    }

    public double getCpuUtilization() {
        return cpuUtilization;
    }

    public double getThroughput() {
        return throughput;
    }
}

