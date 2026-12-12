package com.cpuschsim.model;

import com.cpuschsim.validation.ValidationException;

import java.util.Objects;

/**
 * Immutable representation of a process submitted to the CPU scheduler.
 *
 * <p>Convention: Lower integer priority values represent higher scheduling
 * priority (e.g., priority 0 is higher than priority 3).</p>
 */
public final class ProcessInput {

    private final String pid;
    private final int arrivalTime;
    private final int burstTime;
    private final int priority;
    private final int inputOrder;

    /**
     * Creates a validated ProcessInput instance.
     *
     * @param pid         unique non-empty process identifier (cannot be "IDLE")
     * @param arrivalTime arrival time in CPU ticks (must be >= 0)
     * @param burstTime   required CPU burst duration in ticks (must be >= 1)
     * @param priority    scheduling priority (must be >= 0; lower = higher priority)
     * @param inputOrder  zero-based submission order used as deterministic tie-breaker
     */
    public ProcessInput(String pid, int arrivalTime, int burstTime, int priority, int inputOrder) {
        if (pid == null || pid.trim().isEmpty()) {
            throw new ValidationException("Process ID must not be empty.");
        }
        String trimmedPid = pid.trim();
        if ("IDLE".equalsIgnoreCase(trimmedPid)) {
            throw new ValidationException("Process ID 'IDLE' is reserved for CPU idle intervals.");
        }
        if (arrivalTime < 0) {
            throw new ValidationException("Arrival Time must be 0 or greater (got " + arrivalTime + ").");
        }
        if (burstTime <= 0) {
            throw new ValidationException("Burst Time must be at least 1 (got " + burstTime + ").");
        }
        if (priority < 0) {
            throw new ValidationException("Priority must be 0 or greater (got " + priority + ").");
        }
        if (inputOrder < 0) {
            throw new ValidationException("Input order must be non-negative.");
        }

        this.pid = trimmedPid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
        this.inputOrder = inputOrder;
    }

    /**
     * Convenience constructor defaulting inputOrder to 0.
     */
    public ProcessInput(String pid, int arrivalTime, int burstTime, int priority) {
        this(pid, arrivalTime, burstTime, priority, 0);
    }

    public String getPid() {
        return pid;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getPriority() {
        return priority;
    }

    public int getInputOrder() {
        return inputOrder;
    }

    /**
     * Returns a copy of this process with the specified input order.
     */
    public ProcessInput withInputOrder(int newOrder) {
        return new ProcessInput(pid, arrivalTime, burstTime, priority, newOrder);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProcessInput that)) {
            return false;
        }
        return arrivalTime == that.arrivalTime
                && burstTime == that.burstTime
                && priority == that.priority
                && inputOrder == that.inputOrder
                && pid.equals(that.pid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pid, arrivalTime, burstTime, priority, inputOrder);
    }

    @Override
    public String toString() {
        return String.format("%s [AT=%d, BT=%d, P=%d]", pid, arrivalTime, burstTime, priority);
    }
}

