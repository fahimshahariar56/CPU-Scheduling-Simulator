package com.cpuschsim.model;

/**
 * Immutable scheduling metrics calculated for a single completed process.
 *
 * <p>Formulas enforced at construction time:
 * <ul>
 *   <li>TAT (Turnaround Time) = CT - AT</li>
 *   <li>WT  (Waiting Time)    = TAT - BT</li>
 *   <li>RT  (Response Time)   = First Start Time - AT</li>
 * </ul>
 * </p>
 */
public final class ProcessResult {

    private final String pid;
    private final int arrivalTime;
    private final int burstTime;
    private final int priority;
    private final int inputOrder;
    private final int firstStartTime;
    private final int completionTime;
    private final int turnaroundTime;
    private final int waitingTime;
    private final int responseTime;

    /**
     * Constructs a ProcessResult and derives TAT, WT, and RT from timing invariants.
     *
     * @param input          original process specification
     * @param firstStartTime tick when the process first received the CPU
     * @param completionTime tick when the process finished execution (CT)
     */
    public ProcessResult(ProcessInput input, int firstStartTime, int completionTime) {
        if (input == null) {
            throw new IllegalArgumentException("ProcessInput must not be null.");
        }
        int at = input.getArrivalTime();
        int bt = input.getBurstTime();
        if (firstStartTime < at) {
            throw new IllegalArgumentException(
                    "First start time (" + firstStartTime + ") cannot precede arrival time (" + at + ").");
        }
        if (completionTime < firstStartTime + bt) {
            throw new IllegalArgumentException(
                    "Completion time (" + completionTime + ") is inconsistent with firstStart ("
                            + firstStartTime + ") + burst (" + bt + ").");
        }

        this.pid = input.getPid();
        this.arrivalTime = at;
        this.burstTime = bt;
        this.priority = input.getPriority();
        this.inputOrder = input.getInputOrder();
        this.firstStartTime = firstStartTime;
        this.completionTime = completionTime;
        this.turnaroundTime = completionTime - at;
        this.waitingTime = this.turnaroundTime - bt;
        this.responseTime = firstStartTime - at;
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

    public int getFirstStartTime() {
        return firstStartTime;
    }

    public int getCompletionTime() {
        return completionTime;
    }

    public int getTurnaroundTime() {
        return turnaroundTime;
    }

    public int getWaitingTime() {
        return waitingTime;
    }

    public int getResponseTime() {
        return responseTime;
    }
}

