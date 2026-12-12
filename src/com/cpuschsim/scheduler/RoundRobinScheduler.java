package com.cpuschsim.scheduler;

import com.cpuschsim.model.GanttSlice;
import com.cpuschsim.model.ProcessInput;
import com.cpuschsim.model.ProcessResult;
import com.cpuschsim.model.SimulationResult;
import com.cpuschsim.validation.ValidationException;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

/**
 * Round Robin (Preemptive) CPU scheduling algorithm.
 *
 * <p>Each ready process executes for at most {@code timeQuantum} ticks per turn.
 * Processes arriving up to the end of a time slice are appended to the ready queue
 * before a preempted running process is re-queued.</p>
 */
public class RoundRobinScheduler extends AbstractScheduler {

    private final int timeQuantum;

    /**
     * Creates a Round Robin scheduler with the given positive time quantum.
     *
     * @param timeQuantum maximum CPU ticks per turn (must be >= 1)
     */
    public RoundRobinScheduler(int timeQuantum) {
        if (timeQuantum <= 0) {
            throw new ValidationException("Time Quantum must be at least 1 (got " + timeQuantum + ").");
        }
        this.timeQuantum = timeQuantum;
    }

    public int getTimeQuantum() {
        return timeQuantum;
    }

    @Override
    public String getName() {
        return "Round Robin (Preemptive, Q=" + timeQuantum + ")";
    }

    @Override
    public String getShortName() {
        return "RR (Q=" + timeQuantum + ")";
    }

    @Override
    public boolean isPreemptive() {
        return true;
    }

    @Override
    public SimulationResult schedule(List<ProcessInput> processes) {
        List<ProcessInput> sorted = prepareSortedProcesses(processes);
        int n = sorted.size();

        int[] remainingBurst = new int[n];
        int[] firstStart = new int[n];
        int[] completionTime = new int[n];
        Arrays.fill(firstStart, -1);

        for (int i = 0; i < n; i++) {
            remainingBurst[i] = sorted.get(i).getBurstTime();
        }

        Queue<Integer> readyQueue = new ArrayDeque<>();
        List<GanttSlice> slices = new ArrayList<>();

        int currentTime = 0;
        int nextArrivalIndex = 0;
        int completedCount = 0;

        while (completedCount < n) {
            // Enqueue any processes that have arrived by currentTime.
            while (nextArrivalIndex < n && sorted.get(nextArrivalIndex).getArrivalTime() <= currentTime) {
                readyQueue.offer(nextArrivalIndex);
                nextArrivalIndex++;
            }

            if (readyQueue.isEmpty()) {
                // CPU is idle until the next process arrives.
                int nextArrival = sorted.get(nextArrivalIndex).getArrivalTime();
                slices.add(GanttSlice.idle(currentTime, nextArrival));
                currentTime = nextArrival;
                continue;
            }

            int idx = readyQueue.poll();
            ProcessInput proc = sorted.get(idx);

            if (firstStart[idx] == -1) {
                firstStart[idx] = currentTime;
            }

            int execDuration = Math.min(timeQuantum, remainingBurst[idx]);
            int sliceEnd = currentTime + execDuration;
            remainingBurst[idx] -= execDuration;

            slices.add(new GanttSlice(
                    proc.getPid(),
                    false,
                    currentTime,
                    sliceEnd,
                    remainingBurst[idx]));

            currentTime = sliceEnd;

            // Standard RR rule: admit arrivals up to currentTime before re-queuing preempted process.
            while (nextArrivalIndex < n && sorted.get(nextArrivalIndex).getArrivalTime() <= currentTime) {
                readyQueue.offer(nextArrivalIndex);
                nextArrivalIndex++;
            }

            if (remainingBurst[idx] > 0) {
                readyQueue.offer(idx);
            } else {
                completionTime[idx] = currentTime;
                completedCount++;
            }
        }

        List<ProcessResult> results = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            results.add(new ProcessResult(sorted.get(i), firstStart[i], completionTime[i]));
        }

        return new SimulationResult(getName(), timeQuantum, results, slices);
    }
}

