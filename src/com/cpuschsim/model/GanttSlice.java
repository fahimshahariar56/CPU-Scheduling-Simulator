package com.cpuschsim.model;

/**
 * Represents a contiguous execution interval (or CPU idle gap) on the Gantt chart.
 */
public final class GanttSlice {

    private final String pid;
    private final boolean idle;
    private final int startTime;
    private final int endTime;
    private final int remainingAfter;

    /**
     * Creates a Gantt chart slice.
     *
     * @param pid            process ID or "IDLE"
     * @param idle           true if the CPU was idle during this interval
     * @param startTime      inclusive start tick (>= 0)
     * @param endTime        exclusive end tick (> startTime)
     * @param remainingAfter remaining burst time for the process after this slice (0 for idle or completed)
     */
    public GanttSlice(String pid, boolean idle, int startTime, int endTime, int remainingAfter) {
        if (pid == null || pid.isBlank()) {
            throw new IllegalArgumentException("Slice PID must not be blank.");
        }
        if (startTime < 0 || endTime <= startTime) {
            throw new IllegalArgumentException(
                    "Invalid slice interval [" + startTime + ", " + endTime + "].");
        }
        if (remainingAfter < 0) {
            throw new IllegalArgumentException("Remaining burst cannot be negative.");
        }
        this.pid = pid;
        this.idle = idle;
        this.startTime = startTime;
        this.endTime = endTime;
        this.remainingAfter = remainingAfter;
    }

    /**
     * Factory method for a CPU idle interval.
     */
    public static GanttSlice idle(int startTime, int endTime) {
        return new GanttSlice("IDLE", true, startTime, endTime, 0);
    }

    public String getPid() {
        return pid;
    }

    public boolean isIdle() {
        return idle;
    }

    public int getStartTime() {
        return startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public int getDuration() {
        return endTime - startTime;
    }

    public int getRemainingAfter() {
        return remainingAfter;
    }

    @Override
    public String toString() {
        return String.format("%s [%d -> %d]", pid, startTime, endTime);
    }
}

