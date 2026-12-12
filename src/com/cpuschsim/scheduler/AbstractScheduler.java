package com.cpuschsim.scheduler;

import com.cpuschsim.model.GanttSlice;
import com.cpuschsim.model.ProcessInput;
import com.cpuschsim.model.ProcessResult;
import com.cpuschsim.model.SimulationResult;
import com.cpuschsim.validation.ProcessValidator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Shared base class for CPU schedulers providing input normalization,
 * deterministic tie-breaking, CPU idle handling, and non-preemptive ready-pool execution.
 */
public abstract class AbstractScheduler implements SchedulingAlgorithm {

    /**
     * Standard deterministic tie-breaker by arrival time, then submission order.
     */
    protected static final Comparator<ProcessInput> BY_ARRIVAL_THEN_ORDER =
            Comparator.comparingInt(ProcessInput::getArrivalTime)
                    .thenComparingInt(ProcessInput::getInputOrder);

    /**
     * Validates the process list and returns a sorted defensive copy by arrival time and input order.
     * If callers created processes without distinct inputOrder values (e.g., using the 4-arg
     * constructor), submission indices are normalized so ties and result ordering remain deterministic.
     */
    protected List<ProcessInput> prepareSortedProcesses(List<ProcessInput> processes) {
        ProcessValidator.validateProcessList(processes);
        boolean distinctOrders = hasDistinctInputOrders(processes);
        List<ProcessInput> copy = new ArrayList<>(processes.size());
        for (int i = 0; i < processes.size(); i++) {
            ProcessInput p = processes.get(i);
            int order = distinctOrders ? p.getInputOrder() : i;
            copy.add(p.withInputOrder(order));
        }
        copy.sort(BY_ARRIVAL_THEN_ORDER);
        return copy;
    }

    private static boolean hasDistinctInputOrders(List<ProcessInput> processes) {
        java.util.Set<Integer> seen = new java.util.HashSet<>(processes.size());
        for (ProcessInput p : processes) {
            if (!seen.add(p.getInputOrder())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Executes any non-preemptive scheduling strategy that selects the next process
     * from all arrived, uncompleted processes according to {@code readyComparator}.
     *
     * @param processes       validated input list
     * @param readyComparator comparator choosing the highest-priority ready process
     * @return computed SimulationResult
     */
    protected SimulationResult runNonPreemptiveReadyPool(
            List<ProcessInput> processes,
            Comparator<ProcessInput> readyComparator) {

        List<ProcessInput> remaining = prepareSortedProcesses(processes);
        List<ProcessResult> results = new ArrayList<>(remaining.size());
        List<GanttSlice> slices = new ArrayList<>();

        int currentTime = 0;
        while (!remaining.isEmpty()) {
            ProcessInput selected = null;
            int selectedIndex = -1;

            for (int i = 0; i < remaining.size(); i++) {
                ProcessInput candidate = remaining.get(i);
                if (candidate.getArrivalTime() <= currentTime) {
                    if (selected == null || readyComparator.compare(candidate, selected) < 0) {
                        selected = candidate;
                        selectedIndex = i;
                    }
                }
            }

            if (selected == null) {
                // No process has arrived yet: advance CPU clock to the earliest upcoming arrival.
                int nextArrival = remaining.get(0).getArrivalTime();
                slices.add(GanttSlice.idle(currentTime, nextArrival));
                currentTime = nextArrival;
                continue;
            }

            remaining.remove(selectedIndex);
            int startTime = currentTime;
            int completionTime = startTime + selected.getBurstTime();
            slices.add(new GanttSlice(selected.getPid(), false, startTime, completionTime, 0));
            results.add(new ProcessResult(selected, startTime, completionTime));
            currentTime = completionTime;
        }

        return new SimulationResult(getName(), null, results, slices);
    }
}

