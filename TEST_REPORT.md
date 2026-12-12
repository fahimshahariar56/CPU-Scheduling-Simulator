# CPU Scheduling Simulator — Audit & Test Report

**Environment**: Windows, OpenJDK Temurin `17.0.21.1`, Java Swing & Java AWT (zero external libraries or databases)  
**Test Execution Date**: 2026-12-12  

---

## 1. Project Overview

**CPU Scheduling Simulator** is a modular Java 17 desktop application implementing four classical CPU scheduling algorithms with interactive Java AWT Gantt charts, process CRUD management, KPI/metrics tables, and four-way algorithm comparison charts:

- **FCFS** (`FCFSScheduler`): First-Come, First-Served (Non-preemptive)
- **SJF** (`SJFScheduler`): Shortest Job First (Non-preemptive)
- **Priority Scheduling** (`PriorityScheduler`): Non-preemptive (`0` = highest priority)
- **Round Robin** (`RoundRobinScheduler`): Preemptive with configurable Time Quantum ($\ge 1$)

---

## 2. Testing Methodology

| Verification Layer | Method | Scope |
|---|---|---|
| **Static Source Code Audit** | Line-by-line code review of all 18 production `.java` files | Algorithm logic, tie-breaking, idle CPU tracking, invariants, validation, Swing EDT safety, AWT layout/painting |
| **Automated Algorithm & Math Suite** (`SchedulerTestSuite`) | Automated Java assertions against **independently hand-calculated expected outputs** | Normal runs, staggered arrivals, initial/mid-run idle CPU, arrival/burst/priority ties, single process, 100-process workload, RR quantums (`Q=1`, `Q=2`, `Q=3` early finish, `Q=100`), invalid input rejection |
| **Automated Swing GUI Suite** (`GuiAutomationTestSuite`) | Live `MainFrame` execution on Swing EDT driving buttons, forms, tables, combos, sliders, and modal dialogs | Startup state, preset loading, Clear All, Add, invalid-input error dialogs, Edit, Delete, Run Simulation, Timeline controls, Compare All 4, and offscreen AWT pixel verification |
| **Screenshot Evidence Inspection** | Window painting captured to PNGs in `test-evidence/` | Visual verification of layout, encoding, idle hatching, comparison charts, and alignment |

---

## 3. Automated Test Cases (Input, Expected Output, Actual Output, Status)

### A. Algorithm, Edge-Case & Mathematical Verification (`SchedulerTestSuite`)

| ID | Scenario & Input | Independent Expected Output | Actual Output Observed | Status |
|---|---|---|---|---|
| **TC-01** | **FCFS Normal (All AT=0)**: `P1(0,24,3)`, `P2(0,3,1)`, `P3(0,3,2)` | Gantt: `P1[0->24], P2[24->27], P3[27->30]`; AvgWT=`17.00`, AvgTAT=`27.00`, AvgRT=`17.00`, Util=`100.0%`, Throughput=`0.100`, Total=`30`, Idle=`0` | `AvgWT=17.00, AvgTAT=27.00, AvgRT=17.00, Util=100.0%, Total=30, Idle=0` | **PASS** |
| **TC-02** | **FCFS Staggered + Mid Idle**: `P1(2,4,1)`, `P2(0,3,2)`, `P3(10,2,0)` | Gantt: `P2[0->3], P1[3->7], IDLE[7->10], P3[10->12]`; AvgWT=`0.33`, AvgTAT=`3.33`, AvgRT=`0.33`, Util=`75.0%`, Throughput=`0.250`, Total=`12`, Idle=`3` | `AvgWT=0.33, AvgTAT=3.33, AvgRT=0.33, Util=75.0%, Total=12, Idle=3` | **PASS** |
| **TC-03** | **FCFS Initial Idle + Arrival Tie**: `P1(3,4,1)`, `P2(3,2,0)` | Gantt: `IDLE[0->3], P1[3->7], P2[7->9]`; AvgWT=`2.00`, AvgTAT=`5.00`, AvgRT=`2.00`, Util=`66.7%`, Total=`9`, Idle=`3` | `AvgWT=2.00, AvgTAT=5.00, AvgRT=2.00, Util=66.7%, Total=9, Idle=3` | **PASS** |
| **TC-04** | **SJF Different Arrivals + Burst Tie**: `P1(0,7,2)`, `P2(2,4,1)`, `P3(4,1,3)`, `P4(5,4,2)` | Gantt: `P1[0->7], P3[7->8], P2[8->12], P4[12->16]`; AvgWT=`4.00`, AvgTAT=`8.00`, AvgRT=`4.00`, Util=`100.0%`, Total=`16`, Idle=`0` | `AvgWT=4.00, AvgTAT=8.00, AvgRT=4.00, Util=100.0%, Total=16, Idle=0` | **PASS** |
| **TC-05** | **SJF Equal BT & Equal AT**: `P1(0,5,2)`, `P2(0,5,1)`, `P3(0,5,3)` | Gantt: `P1[0->5], P2[5->10], P3[10->15]`; AvgWT=`5.00`, AvgTAT=`10.00`, Total=`15` | `AvgWT=5.00, AvgTAT=10.00, AvgRT=5.00, Util=100.0%, Total=15, Idle=0` | **PASS** |
| **TC-06** | **SJF Initial & Mid Idle**: `P1(2,3,1)`, `P2(8,2,1)`, `P3(8,4,1)` | Gantt: `IDLE[0->2], P1[2->5], IDLE[5->8], P2[8->10], P3[10->14]`; Idle=`5`, Util=`64.3%`, Total=`14` | `AvgWT=0.67, AvgTAT=3.67, AvgRT=0.67, Util=64.3%, Total=14, Idle=5` | **PASS** |
| **TC-07** | **Priority Staggered + Tie + Idle**: `P1(0,4,2)`, `P2(1,3,1)`, `P3(2,2,1)`, `P4(12,2,0)` | Gantt: `P1[0->4], P2[4->7], P3[7->9], IDLE[9->12], P4[12->14]`; AvgWT=`2.00`, AvgTAT=`4.75`, Idle=`3`, Total=`14` | `AvgWT=2.00, AvgTAT=4.75, AvgRT=2.00, Util=78.6%, Total=14, Idle=3` | **PASS** |
| **TC-08** | **Priority Equal P & AT**: `P1(0,6,2)`, `P2(0,3,2)`, `P3(0,2,2)` | Gantt: `P1[0->6], P2[6->9], P3[9->11]`; AvgWT=`5.00`, AvgTAT=`8.67`, Total=`11` | `AvgWT=5.00, AvgTAT=8.67, AvgRT=5.00, Util=100.0%, Total=11, Idle=0` | **PASS** |
| **TC-09** | **Round Robin (Q=2) Staggered**: `P1(0,5,1)`, `P2(1,3,1)`, `P3(2,1,1)` | Gantt: `P1[0->2], P2[2->4], P3[4->5], P1[5->7], P2[7->8], P1[8->9]`; AvgWT=`3.33`, AvgTAT=`6.33`, AvgRT=`1.00` | `AvgWT=3.33, AvgTAT=6.33, AvgRT=1.00, Util=100.0%, Total=9, Idle=0` | **PASS** |
| **TC-10** | **RR Quantums (Q=1, Early Finish Q=3, Q=100)**: 2-process Q=1; `P1(0,1), P2(0,4)` Q=3; `STANDARD_MIX` Q=100 | Q=1 alternates 1 tick (`AvgWT=1.50, AvgRT=0.50`); Q=3 completes P1 at `t=1` and starts P2 at `t=1`; Q=100 matches FCFS | All 3 quantum variants matched expected values exactly | **PASS** |
| **TC-11** | **RR Initial & Mid Idle (Q=2)**: `P1(2,3,1)`, `P2(10,4,1)` | Gantt: `IDLE[0->2], P1[2->4], P1[4->5], IDLE[5->10], P2[10->12], P2[12->14]`; Idle=`7`, Util=`50.0%` | `AvgWT=0.00, AvgTAT=3.50, AvgRT=0.00, Util=50.0%, Total=14, Idle=7` | **PASS** |
| **TC-12** | **Single Process (AT=0 & AT=5)**: `P1(0,4,1)` and `P1(5,3,2)` across all 4 algos | AT=0: `CT=4, TAT=4, WT=0, RT=0, Util=100%`; AT=5: `CT=8, TAT=3, WT=0, RT=0, Idle=5, Util=37.5%` | All 4 algorithms matched expected values | **PASS** |
| **TC-13** | **4-Arg Constructor Tie & Result Order**: `P1(0,5,1)`, `P2(0,2,1)`, `P3(0,2,1)` in SJF | Gantt: `P2[0->2], P3[2->4], P1[4->9]`; Result list preserves `[P1, P2, P3]` | `AvgWT=2.00, AvgTAT=5.00, AvgRT=2.00, Util=100.0%, Total=9, Idle=0` | **PASS** |
| **TC-14** | **Large Workload (100 Processes x 4 Algos)**: 100 generated processes (`totalBurst=634`) | All 4 complete `< 2s`, `count=100`, `totalBurst=634`, invariants hold, `MIN_VALUE` hash PID safe | Completed in `120 ms`; `burst=634`, all invariants verified | **PASS** |
| **TC-15** | **Invalid Input & Validation (15 checks)**: blank/space/reserved `IDLE`/duplicate PID, negative AT/BT/Priority, zero BT/Quantum, non-numeric, `>100000`, empty list | Every invalid case throws `ValidationException` | All 15 rejected with `ValidationException` | **PASS** |
| **TC-16** | **Presets & ComparisonReport**: All 4 `SampleDataProvider.Preset` workloads at `Q=2` | 4 results per preset, all invariants hold, `getBestByWaitingTime()` & `getBestByTurnaroundTime()` minimal | All 4 presets x 4 algorithms verified | **PASS** |

### B. Automated Swing GUI Tests (`GuiAutomationTestSuite`)

| ID | GUI Feature & Action | Expected Behavior | Actual Observed Behavior | Status |
|---|---|---|---|---|
| **GUI-01** | Startup `MainFrame` | 5 queue rows, 5 metrics rows, 4 comparison rows, `Update`/`Delete` disabled, colored Gantt pixels rendered | All counts & states matched; Gantt pixels verified | **PASS** |
| **GUI-02** | Load Preset (`IDLE_AND_TIES`) | Queue=4, Metrics=4, hatched `IDLE` & process slices rendered | Matched; saved `test-evidence/gui_idle_ties.png` | **PASS** |
| **GUI-03** | `Clear All` button | Queue=0, Metrics=0, Comparison=0 | All 3 tables & panels cleared synchronously | **PASS** |
| **GUI-04** | Add processes (`P1(0,5,2)`, `P2(1,3,1)`, `P3(2,2,3)`) | 3 rows added to queue table | `queueTable.getRowCount() == 3` | **PASS** |
| **GUI-05** | Invalid BT=`0` and duplicate PID=`p1` | Modal `JOptionPane` shows validation error; queue remains 3 rows | Captured `"Burst Time must be at least 1."` and duplicate PID dialog; queue stayed `3` | **PASS** |
| **GUI-06** | Edit `P2` burst time `3 -> 6` (`Update`) | `Update`/`Delete` enabled on row select; cell updates to `6` | Updated to `6` without exception | **PASS** |
| **GUI-07** | Delete `P3` (`Delete`) | Queue drops to 2 rows; `Update`/`Delete` disabled | `queueTable.getRowCount() == 2`; buttons disabled | **PASS** |
| **GUI-08** | Run `Round Robin (Q=2)` on `P1(0,5)`, `P2(1,6)` | Tab 0 active; `P1: CT=9, WT=4`; `P2: CT=11, WT=4`; Gantt rendered | Exact CT/WT values verified; saved `test-evidence/gui_rr_tab0.png` | **PASS** |
| **GUI-09** | Timeline controls (`Reset`, `Step`, `Play`, `Pause`, slider) | Slider moves `11 -> 0 -> 2`; `Play` toggles to `Pause` and back | All transitions verified on live slider & button | **PASS** |
| **GUI-10** | `Compare All 4` | Switches to Tab 1; 4 comparison rows; AWT charts sized & painted | Tab 1 active; 4 rows; saved `test-evidence/gui_compare_tab1.png` | **PASS** |

---

## 4. Mathematical Verification

Every test case in `SchedulerTestSuite.assertInvariants(...)` independently validates:
- **Completion Time (`CT`)**: Final execution slice end time for each process matches `ProcessResult.getCompletionTime()`.
- **Turnaround Time (`TAT`)**: `TAT == CT - AT`
- **Waiting Time (`WT`)**: `WT == TAT - BT` and `WT >= 0`
- **Response Time (`RT`)**: `RT == FirstStartTime - AT` and `RT >= 0`
- **Averages**: Arithmetic means across `n` processes match `getAverageWaitingTime()`, `getAverageTurnaroundTime()`, and `getAverageResponseTime()` within `1e-6`.
- **CPU Utilization & Throughput**: `CPU Util == (sum(BT) * 100.0) / totalTime` and `Throughput == n / totalTime` within `1e-6`.
- **Gantt Continuity**: Timeline begins at `t = 0`, `slice[i].endTime == slice[i+1].startTime`, `slice.duration > 0`, and `totalBurstTime + totalIdleTime == totalTime`.

---

## 5. Bugs Found & Fixed During Audit

1. **`ProcessPanel.updateProcess` JTable row-selection crash** (caught by `GUI-06`):
   - `tableModel.fireTableDataChanged()` triggered `ListSelectionListener`, resetting `selectedRowIndex = -1` right before `processTable.setRowSelectionInterval(selectedRowIndex, selectedRowIndex)`, throwing `IllegalArgumentException: Row index out of range`.
   - **Fix**: Saved `int targetRow = selectedRowIndex;` before firing `fireTableRowsUpdated(targetRow, targetRow)`, then restored selection with `targetRow`.
2. **Windows Cp1252 mojibake (`â€”`, `â€¢`)**:
   - Non-ASCII UTF-8 characters in UI string literals rendered as `â€”` and `â€¢` when compiled with Windows default charset.
   - **Fix**: Replaced all non-ASCII characters in `src/` and `test/` with pure ASCII (`-`, `|`) and added `-encoding UTF-8` to `README.md`.
3. **Stacked Gantt row label overlap & clipped 4th row in Comparison tab** (`ComparisonChartPanel.java` & `ComparisonPanel.java`):
   - Hardcoded `left = 96` caused `Priority` / `RR (Q=...)` labels to touch the bars; long algorithm names truncated in the summary table; vertical sizing clipped the 4th Gantt row.
   - **Fix**: Measured dynamic label width (`labelLeft + maxLabelWidth + 14`), added tick overlap protection, widened column `0` to `235px`, and sized charts so all 4 rows fit without vertical clipping.
4. **Gantt viewport/slider & large-workload rendering guards** (`GanttChartPanel.java`):
   - Added `updatingSlider` guard, restricted hover hitboxes to revealed slices during playback, reset horizontal scrollbar on new runs, capped canvas width at `4200px`, and guarded legend overflow on many-process workloads.
5. **4-arg `ProcessInput` ordering & `Integer.MIN_VALUE` PID hash** (`AbstractScheduler.java`, `Theme.java`):
   - Normalized duplicate `inputOrder` values in `prepareSortedProcesses` and replaced `Math.abs(hashCode)` with `Math.floorMod`.
6. **Cross-tab synchronization & `Clear All` state** (`MainFrame.java`, `ProcessPanel.java`, `MetricsPanel.java`, `ComparisonPanel.java`):
   - Synchronized both tabs on run/compare/preset and added `clearResults()` when `Clear All` empties the queue.

---

## 6. Remaining Limitations

- **Priority convention**: Fixed to lower integer = higher priority (`0 = highest`); no UI toggle for reverse priority convention.
- **Discrete integer ticks & bounds**: Time fields accept whole integers up to `100,000` (`ProcessValidator`); fractional burst times and context-switch overhead (`CS > 0`) are not modeled.
- **Round Robin boundary convention**: Simultaneous arrival at exact quantum expiration always enters the ready queue ahead of the re-queued preempted process.
- **Hover/click mouse motion & visual inspection**: `GanttCanvas` hover tooltips and click-to-highlight were verified by code review and visual screenshot inspection (`test-evidence/*.png`), while button/form/table/slider workflows were exercised programmatically via Swing EDT automation.

---

## 7. Final Test Summary

- **Clean Compilation**: `0` errors (`javac --release 17 -encoding UTF-8`)
- **Algorithm & Math Suite (`SchedulerTestSuite`)**: **16 / 16 PASSED**
- **Swing GUI Automation Suite (`GuiAutomationTestSuite`)**: **10 / 10 PASSED**
- **Saved Screenshot Evidence**:
  - `test-evidence/gui_idle_ties.png`
  - `test-evidence/gui_rr_tab0.png`
  - `test-evidence/gui_compare_tab1.png`

