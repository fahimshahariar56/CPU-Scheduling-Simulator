package com.cpuschsim.scheduler;

import com.cpuschsim.model.GanttSlice;
import com.cpuschsim.model.ProcessInput;
import com.cpuschsim.model.ProcessResult;
import com.cpuschsim.model.SimulationResult;

import java.util.ArrayList;
import java.util.List;

/**
 * First-Come, First-Served (FCFS) non-preemptive CPU scheduling algorithm.
 *
 * <p>Processes execute in strict order of arrival time, breaking ties by
 * original submission order. CPU idle gaps are recorded whenever the CPU
 * waits for the next arrival.</p>
 */
public class FCFSScheduler extends AbstractScheduler {

    @Override
    public String getName() {
        return "First-Come, First-Served (FCFS)";
    }

    @Override
    public String getShortName() {
        return "FCFS";
    }

    @Override
    public boolean isPreemptive() {
        return false;
    }

    @Override
    public SimulationResult schedule(List<ProcessInput> processes) {
        List<ProcessInput> ordered = prepareSortedProcesses(processes);
        List<ProcessResult> results = new ArrayList<>(ordered.size());
        List<GanttSlice> slices = new ArrayList<>();

        int currentTime = 0;
        for (ProcessInput process : ordered) {
            if (currentTime < process.getArrivalTime()) {
                slices.add(GanttSlice.idle(currentTime, process.getArrivalTime()));
                currentTime = process.getArrivalTime();
            }

            int startTime = currentTime;
            int completionTime = startTime + process.getBurstTime();
            slices.add(new GanttSlice(process.getPid(), false, startTime, completionTime, 0));
            results.add(new ProcessResult(process, startTime, completionTime));
            currentTime = completionTime;
        }

        return new SimulationResult(getName(), null, results, slices);
    }
}

