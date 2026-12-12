package com.cpuschsim;

import com.cpuschsim.model.GanttSlice;
import com.cpuschsim.model.ProcessInput;
import com.cpuschsim.model.ProcessResult;
import com.cpuschsim.model.SimulationResult;
import com.cpuschsim.scheduler.FCFSScheduler;
import com.cpuschsim.scheduler.PriorityScheduler;
import com.cpuschsim.scheduler.RoundRobinScheduler;
import com.cpuschsim.scheduler.SJFScheduler;
import com.cpuschsim.scheduler.SchedulingAlgorithm;
import com.cpuschsim.service.ComparisonReport;
import com.cpuschsim.service.SampleDataProvider;
import com.cpuschsim.service.SimulationService;
import com.cpuschsim.ui.Theme;
import com.cpuschsim.validation.ProcessValidator;
import com.cpuschsim.validation.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Comprehensive automated verification suite for all four scheduling algorithms,
 * independent mathematical verification, edge cases, large workloads, and input validation.
 */
public final class SchedulerTestSuite {

    private static int passedCount = 0;

    public static void main(String[] args) {
        System.out.println("=== CPU Scheduling Simulator: Algorithm & Math Test Suite ===");

        tc01FcfsNormalAllAtZero();
        tc02FcfsStaggeredAndMidIdle();
        tc03FcfsInitialIdleAndTies();
        tc04SjfDifferentArrivalsAndBurstTie();
        tc05SjfEqualBurstAndArrivalTimes();
        tc06SjfInitialAndMidIdle();
        tc07PriorityDifferentArrivalsTiesAndIdle();
        tc08PriorityEqualPrioritiesAndArrivals();
        tc09RoundRobinQuantum2StaggeredArrivals();
        tc10RoundRobinQuantums1EarlyFinishAndLarge();
        tc11RoundRobinWithInitialAndMidIdle();
        tc12SingleProcessAllAlgorithms();
        tc13FourArgConstructorOrdering();
        tc14LargeWorkload100Processes();
        tc15InvalidInputValidation();
        tc16PresetsAndComparisonReport();

        System.out.println("SUMMARY: " + passedCount + "/" + passedCount + " Algorithm & Math Test Cases PASSED.");
    }

    private static void tc01FcfsNormalAllAtZero() {
        List<ProcessInput> input = List.of(
                new ProcessInput("P1", 0, 24, 3, 0),
                new ProcessInput("P2", 0, 3, 1, 1),
                new ProcessInput("P3", 0, 3, 2, 2)
        );
        SimulationResult res = new FCFSScheduler().schedule(input);
        assertInvariants(res);
        assertGanttOrder(res, "P1[0->24]", "P2[24->27]", "P3[27->30]");

        Map<String, ProcessResult> m = indexByPid(res);
        assertProcess(m.get("P1"), 0, 24, 24, 0, 0);
        assertProcess(m.get("P2"), 24, 27, 27, 24, 24);
        assertProcess(m.get("P3"), 27, 30, 30, 27, 27);

        assertClose(17.0, res.getAverageWaitingTime(), "TC-01 Avg WT");
        assertClose(27.0, res.getAverageTurnaroundTime(), "TC-01 Avg TAT");
        assertClose(17.0, res.getAverageResponseTime(), "TC-01 Avg RT");
        assertClose(100.0, res.getCpuUtilization(), "TC-01 CPU Util");
        assertClose(0.1, res.getThroughput(), "TC-01 Throughput");
        recordPass("TC-01", "FCFS Normal (All AT=0)", formatSummary(res));
    }

    private static void tc02FcfsStaggeredAndMidIdle() {
        List<ProcessInput> input = List.of(
                new ProcessInput("P1", 2, 4, 1, 0),
                new ProcessInput("P2", 0, 3, 2, 1),
                new ProcessInput("P3", 10, 2, 0, 2)
        );
        SimulationResult res = new FCFSScheduler().schedule(input);
        assertInvariants(res);
        assertGanttOrder(res, "P2[0->3]", "P1[3->7]", "IDLE[7->10]", "P3[10->12]");

        Map<String, ProcessResult> m = indexByPid(res);
        assertProcess(m.get("P2"), 0, 3, 3, 0, 0);
        assertProcess(m.get("P1"), 3, 7, 5, 1, 1);
        assertProcess(m.get("P3"), 10, 12, 2, 0, 0);

        assertEquals(3, res.getTotalIdleTime(), "TC-02 Idle");
        assertEquals(12, res.getTotalTime(), "TC-02 Total");
        assertClose(75.0, res.getCpuUtilization(), "TC-02 CPU Util");
        assertClose(0.25, res.getThroughput(), "TC-02 Throughput");
        assertClose(1.0 / 3.0, res.getAverageWaitingTime(), "TC-02 Avg WT");
        assertClose(10.0 / 3.0, res.getAverageTurnaroundTime(), "TC-02 Avg TAT");
        assertClose(1.0 / 3.0, res.getAverageResponseTime(), "TC-02 Avg RT");
        recordPass("TC-02", "FCFS Staggered + Mid Idle", formatSummary(res));
    }

    private static void tc03FcfsInitialIdleAndTies() {
        List<ProcessInput> input = List.of(
                new ProcessInput("P1", 3, 4, 1, 0),
                new ProcessInput("P2", 3, 2, 0, 1)
        );
        SimulationResult res = new FCFSScheduler().schedule(input);
        assertInvariants(res);
        assertGanttOrder(res, "IDLE[0->3]", "P1[3->7]", "P2[7->9]");

        Map<String, ProcessResult> m = indexByPid(res);
        assertProcess(m.get("P1"), 3, 7, 4, 0, 0);
        assertProcess(m.get("P2"), 7, 9, 6, 4, 4);
        assertClose(2.0, res.getAverageWaitingTime(), "TC-03 Avg WT");
        assertClose(5.0, res.getAverageTurnaroundTime(), "TC-03 Avg TAT");
        assertClose(2.0, res.getAverageResponseTime(), "TC-03 Avg RT");
        assertClose(6.0 * 100.0 / 9.0, res.getCpuUtilization(), "TC-03 CPU Util");
        recordPass("TC-03", "FCFS Initial Idle + Arrival Tie", formatSummary(res));
    }

    private static void tc04SjfDifferentArrivalsAndBurstTie() {
        List<ProcessInput> input = List.of(
                new ProcessInput("P1", 0, 7, 2, 0),
                new ProcessInput("P2", 2, 4, 1, 1),
                new ProcessInput("P3", 4, 1, 3, 2),
                new ProcessInput("P4", 5, 4, 2, 3)
        );
        SimulationResult res = new SJFScheduler().schedule(input);
        assertInvariants(res);
        assertGanttOrder(res, "P1[0->7]", "P3[7->8]", "P2[8->12]", "P4[12->16]");

        Map<String, ProcessResult> m = indexByPid(res);
        assertProcess(m.get("P1"), 0, 7, 7, 0, 0);
        assertProcess(m.get("P3"), 7, 8, 4, 3, 3);
        assertProcess(m.get("P2"), 8, 12, 10, 6, 6);
        assertProcess(m.get("P4"), 12, 16, 11, 7, 7);

        assertClose(4.0, res.getAverageWaitingTime(), "TC-04 Avg WT");
        assertClose(8.0, res.getAverageTurnaroundTime(), "TC-04 Avg TAT");
        assertClose(4.0, res.getAverageResponseTime(), "TC-04 Avg RT");
        assertClose(0.25, res.getThroughput(), "TC-04 Throughput");
        recordPass("TC-04", "SJF Non-preemptive + Burst Tie", formatSummary(res));
    }

    private static void tc05SjfEqualBurstAndArrivalTimes() {
        List<ProcessInput> input = List.of(
                new ProcessInput("P1", 0, 5, 2, 0),
                new ProcessInput("P2", 0, 5, 1, 1),
                new ProcessInput("P3", 0, 5, 3, 2)
        );
        SimulationResult res = new SJFScheduler().schedule(input);
        assertInvariants(res);
        assertGanttOrder(res, "P1[0->5]", "P2[5->10]", "P3[10->15]");
        assertClose(5.0, res.getAverageWaitingTime(), "TC-05 Avg WT");
        assertClose(10.0, res.getAverageTurnaroundTime(), "TC-05 Avg TAT");
        recordPass("TC-05", "SJF Equal BT & AT", formatSummary(res));
    }

    private static void tc06SjfInitialAndMidIdle() {
        List<ProcessInput> input = List.of(
                new ProcessInput("P1", 2, 3, 1, 0),
                new ProcessInput("P2", 8, 2, 1, 1),
                new ProcessInput("P3", 8, 4, 1, 2)
        );
        SimulationResult res = new SJFScheduler().schedule(input);
        assertInvariants(res);
        assertGanttOrder(res, "IDLE[0->2]", "P1[2->5]", "IDLE[5->8]", "P2[8->10]", "P3[10->14]");
        assertEquals(5, res.getTotalIdleTime(), "TC-06 Idle");
        assertClose(9.0 * 100.0 / 14.0, res.getCpuUtilization(), "TC-06 Util");
        recordPass("TC-06", "SJF Initial & Mid Idle", formatSummary(res));
    }

    private static void tc07PriorityDifferentArrivalsTiesAndIdle() {
        List<ProcessInput> input = List.of(
                new ProcessInput("P1", 0, 4, 2, 0),
                new ProcessInput("P2", 1, 3, 1, 1),
                new ProcessInput("P3", 2, 2, 1, 2),
                new ProcessInput("P4", 12, 2, 0, 3)
        );
        SimulationResult res = new PriorityScheduler().schedule(input);
        assertInvariants(res);
        assertGanttOrder(res, "P1[0->4]", "P2[4->7]", "P3[7->9]", "IDLE[9->12]", "P4[12->14]");

        Map<String, ProcessResult> m = indexByPid(res);
        assertProcess(m.get("P1"), 0, 4, 4, 0, 0);
        assertProcess(m.get("P2"), 4, 7, 6, 3, 3);
        assertProcess(m.get("P3"), 7, 9, 7, 5, 5);
        assertProcess(m.get("P4"), 12, 14, 2, 0, 0);
        assertEquals(3, res.getTotalIdleTime(), "TC-07 Idle");
        assertClose(2.0, res.getAverageWaitingTime(), "TC-07 Avg WT");
        assertClose(4.75, res.getAverageTurnaroundTime(), "TC-07 Avg TAT");
        recordPass("TC-07", "Priority Staggered + Tie + Idle", formatSummary(res));
    }

    private static void tc08PriorityEqualPrioritiesAndArrivals() {
        List<ProcessInput> input = List.of(
                new ProcessInput("P1", 0, 6, 2, 0),
                new ProcessInput("P2", 0, 3, 2, 1),
                new ProcessInput("P3", 0, 2, 2, 2)
        );
        SimulationResult res = new PriorityScheduler().schedule(input);
        assertInvariants(res);
        assertGanttOrder(res, "P1[0->6]", "P2[6->9]", "P3[9->11]");
        assertClose(5.0, res.getAverageWaitingTime(), "TC-08 Avg WT");
        assertClose(26.0 / 3.0, res.getAverageTurnaroundTime(), "TC-08 Avg TAT");
        recordPass("TC-08", "Priority Equal P & AT", formatSummary(res));
    }

    private static void tc09RoundRobinQuantum2StaggeredArrivals() {
        List<ProcessInput> input = List.of(
                new ProcessInput("P1", 0, 5, 1, 0),
                new ProcessInput("P2", 1, 3, 1, 1),
                new ProcessInput("P3", 2, 1, 1, 2)
        );
        SimulationResult res = new RoundRobinScheduler(2).schedule(input);
        assertInvariants(res);
        assertGanttOrder(res, "P1[0->2]", "P2[2->4]", "P3[4->5]", "P1[5->7]", "P2[7->8]", "P1[8->9]");

        Map<String, ProcessResult> m = indexByPid(res);
        assertProcess(m.get("P1"), 0, 9, 9, 4, 0);
        assertProcess(m.get("P2"), 2, 8, 7, 4, 1);
        assertProcess(m.get("P3"), 4, 5, 3, 2, 2);

        assertClose(10.0 / 3.0, res.getAverageWaitingTime(), "TC-09 Avg WT");
        assertClose(19.0 / 3.0, res.getAverageTurnaroundTime(), "TC-09 Avg TAT");
        assertClose(1.0, res.getAverageResponseTime(), "TC-09 Avg RT");
        recordPass("TC-09", "Round Robin (Q=2) Staggered", formatSummary(res));
    }

    private static void tc10RoundRobinQuantums1EarlyFinishAndLarge() {
        // Q=1
        List<ProcessInput> q1Input = List.of(
                new ProcessInput("P1", 0, 2, 1, 0),
                new ProcessInput("P2", 0, 2, 1, 1)
        );
        SimulationResult rr1 = new RoundRobinScheduler(1).schedule(q1Input);
        assertInvariants(rr1);
        assertGanttOrder(rr1, "P1[0->1]", "P2[1->2]", "P1[2->3]", "P2[3->4]");
        assertClose(1.5, rr1.getAverageWaitingTime(), "TC-10 Q=1 Avg WT");
        assertClose(0.5, rr1.getAverageResponseTime(), "TC-10 Q=1 Avg RT");

        // Early finish before Q=3 expires
        List<ProcessInput> earlyFinish = List.of(
                new ProcessInput("P1", 0, 1, 1, 0),
                new ProcessInput("P2", 0, 4, 1, 1)
        );
        SimulationResult rr3 = new RoundRobinScheduler(3).schedule(earlyFinish);
        assertInvariants(rr3);
        assertGanttOrder(rr3, "P1[0->1]", "P2[1->4]", "P2[4->5]");
        Map<String, ProcessResult> m3 = indexByPid(rr3);
        assertProcess(m3.get("P1"), 0, 1, 1, 0, 0);
        assertProcess(m3.get("P2"), 1, 5, 5, 1, 1);

        // Large Q=100 matches FCFS metrics
        List<ProcessInput> mix = SampleDataProvider.getPreset(SampleDataProvider.Preset.STANDARD_MIX);
        SimulationResult fcfs = new FCFSScheduler().schedule(mix);
        SimulationResult rr100 = new RoundRobinScheduler(100).schedule(mix);
        assertInvariants(rr100);
        assertClose(fcfs.getAverageWaitingTime(), rr100.getAverageWaitingTime(), "TC-10 Q=100 WT == FCFS");
        assertClose(fcfs.getAverageTurnaroundTime(), rr100.getAverageTurnaroundTime(), "TC-10 Q=100 TAT == FCFS");
        assertClose(fcfs.getAverageResponseTime(), rr100.getAverageResponseTime(), "TC-10 Q=100 RT == FCFS");
        recordPass("TC-10", "Round Robin Q=1, Early Finish (Q=3), Q=100", "All 3 quantum variants verified");
    }

    private static void tc11RoundRobinWithInitialAndMidIdle() {
        List<ProcessInput> input = List.of(
                new ProcessInput("P1", 2, 3, 1, 0),
                new ProcessInput("P2", 10, 4, 1, 1)
        );
        SimulationResult res = new RoundRobinScheduler(2).schedule(input);
        assertInvariants(res);
        assertGanttOrder(res, "IDLE[0->2]", "P1[2->4]", "P1[4->5]", "IDLE[5->10]", "P2[10->12]", "P2[12->14]");
        assertEquals(7, res.getTotalIdleTime(), "TC-11 Idle");
        assertClose(50.0, res.getCpuUtilization(), "TC-11 Util");
        recordPass("TC-11", "Round Robin Initial & Mid Idle", formatSummary(res));
    }

    private static void tc12SingleProcessAllAlgorithms() {
        List<ProcessInput> atZero = List.of(new ProcessInput("P1", 0, 4, 1));
        List<ProcessInput> delayed = List.of(new ProcessInput("P1", 5, 3, 2));
        SimulationService service = new SimulationService();

        for (SimulationResult res : service.compareAll(atZero, 2).getResults()) {
            assertInvariants(res);
            ProcessResult pr = res.getProcessResults().get(0);
            assertProcess(pr, 0, 4, 4, 0, 0);
            assertClose(100.0, res.getCpuUtilization(), "Single AT=0 Util");
        }
        for (SimulationResult res : service.compareAll(delayed, 2).getResults()) {
            assertInvariants(res);
            ProcessResult pr = res.getProcessResults().get(0);
            assertProcess(pr, 5, 8, 3, 0, 0);
            assertEquals(5, res.getTotalIdleTime(), "Single delayed idle");
            assertClose(37.5, res.getCpuUtilization(), "Single delayed Util");
        }
        recordPass("TC-12", "Single Process (AT=0 & AT=5) Across 4 Algos", "All 4 algorithms verified");
    }

    private static void tc13FourArgConstructorOrdering() {
        List<ProcessInput> input = List.of(
                new ProcessInput("P1", 0, 5, 1),
                new ProcessInput("P2", 0, 2, 1),
                new ProcessInput("P3", 0, 2, 1)
        );
        SimulationResult sjf = new SJFScheduler().schedule(input);
        assertInvariants(sjf);
        assertGanttOrder(sjf, "P2[0->2]", "P3[2->4]", "P1[4->9]");
        assertEquals("P1", sjf.getProcessResults().get(0).getPid(), "Order [0]");
        assertEquals("P2", sjf.getProcessResults().get(1).getPid(), "Order [1]");
        assertEquals("P3", sjf.getProcessResults().get(2).getPid(), "Order [2]");
        recordPass("TC-13", "4-Arg Constructor Tie & Result Ordering", formatSummary(sjf));
    }

    private static void tc14LargeWorkload100Processes() {
        List<ProcessInput> large = new ArrayList<>(100);
        int expectedTotalBurst = 0;
        for (int i = 0; i < 100; i++) {
            int at = (i * 3) % 40;
            int bt = 1 + (i % 12);
            int pr = i % 7;
            expectedTotalBurst += bt;
            large.add(new ProcessInput("P" + (i + 1), at, bt, pr, i));
        }

        List<SchedulingAlgorithm> algorithms = List.of(
                new FCFSScheduler(),
                new SJFScheduler(),
                new PriorityScheduler(),
                new RoundRobinScheduler(4)
        );

        long startMs = System.currentTimeMillis();
        for (SchedulingAlgorithm alg : algorithms) {
            SimulationResult res = alg.schedule(large);
            assertInvariants(res);
            assertEquals(100, res.getProcessResults().size(), alg.getShortName() + " count");
            assertEquals(expectedTotalBurst, res.getTotalBurstTime(), alg.getShortName() + " burst sum");
            assertTrue(Theme.colorForPid("polygenelubricants") != null, "MIN_VALUE hash safe");
        }
        long elapsedMs = System.currentTimeMillis() - startMs;
        assertTrue(elapsedMs < 2000, "100-process suite completed within 2s (actual " + elapsedMs + "ms)");
        recordPass("TC-14", "Large Workload (100 Processes x 4 Algos)", "Completed in " + elapsedMs + " ms; burst=" + expectedTotalBurst);
    }

    private static void tc15InvalidInputValidation() {
        List<ProcessInput> existing = List.of(new ProcessInput("P1", 0, 4, 1, 0));
        assertThrowsValidation(() -> ProcessValidator.parseAndValidate("", "0", "4", "1", existing, -1), "Empty PID");
        assertThrowsValidation(() -> ProcessValidator.parseAndValidate("   ", "0", "4", "1", existing, -1), "Whitespace PID");
        assertThrowsValidation(() -> ProcessValidator.parseAndValidate("P 1", "0", "4", "1", existing, -1), "Space in PID");
        assertThrowsValidation(() -> ProcessValidator.parseAndValidate("IDLE", "0", "4", "1", existing, -1), "Reserved IDLE");
        assertThrowsValidation(() -> ProcessValidator.parseAndValidate("p1", "0", "4", "1", existing, -1), "Duplicate PID");
        assertThrowsValidation(() -> ProcessValidator.parseAndValidate("P2", "-1", "4", "1", existing, -1), "Negative AT");
        assertThrowsValidation(() -> ProcessValidator.parseAndValidate("P2", "0", "0", "1", existing, -1), "Zero BT");
        assertThrowsValidation(() -> ProcessValidator.parseAndValidate("P2", "0", "-3", "1", existing, -1), "Negative BT");
        assertThrowsValidation(() -> ProcessValidator.parseAndValidate("P2", "0", "4", "-2", existing, -1), "Negative Priority");
        assertThrowsValidation(() -> ProcessValidator.parseAndValidate("P2", "abc", "4", "1", existing, -1), "Non-numeric AT");
        assertThrowsValidation(() -> ProcessValidator.parseAndValidate("P2", "0", "100001", "1", existing, -1), "Exceeds max bound");
        assertThrowsValidation(() -> ProcessValidator.validateTimeQuantum("0"), "Zero Quantum");
        assertThrowsValidation(() -> ProcessValidator.validateTimeQuantum("-2"), "Negative Quantum");
        assertThrowsValidation(() -> new RoundRobinScheduler(0), "RR Zero Quantum");
        assertThrowsValidation(() -> new FCFSScheduler().schedule(List.of()), "Empty list");
        recordPass("TC-15", "Invalid Input & Error Handling (15 checks)", "All 15 rejected with ValidationException");
    }

    private static void tc16PresetsAndComparisonReport() {
        SimulationService service = new SimulationService();
        for (SampleDataProvider.Preset preset : SampleDataProvider.Preset.values()) {
            List<ProcessInput> procs = SampleDataProvider.getPreset(preset);
            ComparisonReport report = service.compareAll(procs, 2);
            assertEquals(4, report.getResults().size(), "4 algos for " + preset);
            for (SimulationResult res : report.getResults()) {
                assertInvariants(res);
            }
            SimulationResult bestWt = report.getBestByWaitingTime();
            SimulationResult bestTat = report.getBestByTurnaroundTime();
            for (SimulationResult res : report.getResults()) {
                assertTrue(bestWt.getAverageWaitingTime() <= res.getAverageWaitingTime() + 1e-9, "Best WT");
                assertTrue(bestTat.getAverageTurnaroundTime() <= res.getAverageTurnaroundTime() + 1e-9, "Best TAT");
            }
        }
        recordPass("TC-16", "All 4 Presets + ComparisonReport Optimal Checks", "4 presets x 4 algorithms verified");
    }

    static void assertInvariants(SimulationResult res) {
        List<GanttSlice> slices = res.getGanttSlices();
        assertTrue(!slices.isEmpty(), "Gantt slices non-empty");
        assertEquals(0, slices.get(0).getStartTime(), "Timeline starts at t=0");

        int prevEnd = 0;
        int burstSum = 0;
        int idleSum = 0;
        for (GanttSlice slice : slices) {
            assertEquals(prevEnd, slice.getStartTime(), "Continuity at " + slice);
            assertTrue(slice.getDuration() > 0, "Positive slice duration");
            if (slice.isIdle()) {
                idleSum += slice.getDuration();
            } else {
                burstSum += slice.getDuration();
            }
            prevEnd = slice.getEndTime();
        }
        assertEquals(res.getTotalTime(), prevEnd, "TotalTime == final end");
        assertEquals(res.getTotalBurstTime(), burstSum, "TotalBurst == non-idle sum");
        assertEquals(res.getTotalIdleTime(), idleSum, "TotalIdle == idle sum");
        assertEquals(res.getTotalTime(), burstSum + idleSum, "TotalTime == burst + idle");

        double sumWt = 0;
        double sumTat = 0;
        double sumRt = 0;
        for (ProcessResult pr : res.getProcessResults()) {
            assertEquals(pr.getCompletionTime() - pr.getArrivalTime(), pr.getTurnaroundTime(), "TAT = CT - AT");
            assertEquals(pr.getTurnaroundTime() - pr.getBurstTime(), pr.getWaitingTime(), "WT = TAT - BT");
            assertEquals(pr.getFirstStartTime() - pr.getArrivalTime(), pr.getResponseTime(), "RT = Start - AT");
            assertTrue(pr.getWaitingTime() >= 0, "WT >= 0");
            assertTrue(pr.getResponseTime() >= 0, "RT >= 0");
            sumWt += pr.getWaitingTime();
            sumTat += pr.getTurnaroundTime();
            sumRt += pr.getResponseTime();
        }
        int n = res.getProcessResults().size();
        assertClose(sumWt / n, res.getAverageWaitingTime(), "Avg WT formula");
        assertClose(sumTat / n, res.getAverageTurnaroundTime(), "Avg TAT formula");
        assertClose(sumRt / n, res.getAverageResponseTime(), "Avg RT formula");
        assertClose((burstSum * 100.0) / res.getTotalTime(), res.getCpuUtilization(), "CPU Util formula");
        assertClose((double) n / res.getTotalTime(), res.getThroughput(), "Throughput formula");
    }

    private static void assertGanttOrder(SimulationResult res, String... expectedTokens) {
        List<GanttSlice> slices = res.getGanttSlices();
        assertEquals(expectedTokens.length, slices.size(), "Gantt slice count");
        for (int i = 0; i < expectedTokens.length; i++) {
            GanttSlice s = slices.get(i);
            String actual = s.getPid() + "[" + s.getStartTime() + "->" + s.getEndTime() + "]";
            assertEquals(expectedTokens[i], actual, "Gantt slice #" + i);
        }
    }

    private static Map<String, ProcessResult> indexByPid(SimulationResult res) {
        return res.getProcessResults().stream()
                .collect(Collectors.toMap(ProcessResult::getPid, Function.identity()));
    }

    private static void assertProcess(
            ProcessResult actual, int expectedStart, int expectedCt, int expectedTat, int expectedWt, int expectedRt) {
        assertTrue(actual != null, "ProcessResult non-null");
        assertEquals(expectedStart, actual.getFirstStartTime(), actual.getPid() + " firstStart");
        assertEquals(expectedCt, actual.getCompletionTime(), actual.getPid() + " CT");
        assertEquals(expectedTat, actual.getTurnaroundTime(), actual.getPid() + " TAT");
        assertEquals(expectedWt, actual.getWaitingTime(), actual.getPid() + " WT");
        assertEquals(expectedRt, actual.getResponseTime(), actual.getPid() + " RT");
    }

    private static String formatSummary(SimulationResult res) {
        return String.format("AvgWT=%.2f, AvgTAT=%.2f, AvgRT=%.2f, Util=%.1f%%, Total=%d, Idle=%d",
                res.getAverageWaitingTime(), res.getAverageTurnaroundTime(),
                res.getAverageResponseTime(), res.getCpuUtilization(),
                res.getTotalTime(), res.getTotalIdleTime());
    }

    private static void recordPass(String id, String name, String detail) {
        passedCount++;
        System.out.println("[PASS] " + id + " | " + name + " | " + detail);
    }

    private static void assertThrowsValidation(Runnable action, String label) {
        try {
            action.run();
            throw new AssertionError("Expected ValidationException for: " + label);
        } catch (ValidationException expected) {
            // Expected
        }
    }

    static void assertTrue(boolean condition, String msg) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + msg);
        }
    }

    static void assertEquals(int expected, int actual, String msg) {
        if (expected != actual) {
            throw new AssertionError(msg + " - expected " + expected + " but got " + actual);
        }
    }

    static void assertEquals(String expected, String actual, String msg) {
        if (!expected.equals(actual)) {
            throw new AssertionError(msg + " - expected " + expected + " but got " + actual);
        }
    }

    static void assertClose(double expected, double actual, String msg) {
        if (Math.abs(expected - actual) > 1e-6) {
            throw new AssertionError(msg + " - expected " + expected + " but got " + actual);
        }
    }
}
