# CPU Scheduling Simulator — Project Structure & Implementation Plan

## 1. Overview
A modular Java 17 & Java Swing desktop application for simulating and comparing classical Operating System CPU scheduling algorithms without external libraries or databases.

### Implemented Algorithms
1. **FCFS** (First-Come, First-Served — Non-preemptive)
2. **SJF** (Shortest Job First — Non-preemptive)
3. **Priority Scheduling** (Non-preemptive; lower integer indicates higher priority)
4. **Round Robin** (Preemptive, configurable Time Quantum $\ge 1$)

### Core Metrics Computed
- **CT** (Completion Time): Time at which a process finishes execution.
- **TAT** (Turnaround Time): `CT - AT`
- **WT** (Waiting Time): `TAT - BT`
- **RT** (Response Time): `First Start Time - AT`
- **Averages**: Mean WT, Mean TAT, Mean RT, CPU Utilization %, Throughput, and Total Idle Time.

---

## 2. Project Directory Structure

```text
CPU-Scheduling-Simulator/
├── docs/
│   └── IMPLEMENTATION_PLAN.md
├── src/
│   └── com/
│       └── cpuschsim/
│           ├── Main.java
│           ├── model/
│           │   ├── GanttSlice.java
│           │   ├── ProcessInput.java
│           │   ├── ProcessResult.java
│           │   └── SimulationResult.java
│           ├── validation/
│           │   ├── ProcessValidator.java
│           │   └── ValidationException.java
│           ├── scheduler/
│           │   ├── SchedulingAlgorithm.java
│           │   ├── AbstractScheduler.java
│           │   ├── FCFSScheduler.java
│           │   ├── SJFScheduler.java
│           │   ├── PriorityScheduler.java
│           │   └── RoundRobinScheduler.java
│           ├── service/
│           │   ├── ComparisonReport.java
│           │   ├── SampleDataProvider.java
│           │   └── SimulationService.java
│           └── ui/
│               ├── Theme.java
│               ├── ProcessPanel.java
│               ├── GanttChartPanel.java
│               ├── ComparisonChartPanel.java
│               ├── ComparisonPanel.java
│               ├── MetricsPanel.java
│               └── MainFrame.java
├── test/
│   └── com/
│       └── cpuschsim/
│           └── SchedulerTestSuite.java
└── README.md
```

---

## 3. Module-by-Module Implementation Plan

### Module 1: Domain Models & Validation (`model`, `validation`)
- `ProcessInput`: Validated immutable process definition (`pid`, `arrivalTime`, `burstTime`, `priority`, `inputOrder`).
- `GanttSlice`: Execution or CPU Idle interval (`pid`, `idle`, `startTime`, `endTime`, `remainingAfter`).
- `ProcessResult`: Per-process metrics (`AT`, `BT`, `Priority`, `firstStartTime`, `CT`, `TAT`, `WT`, `RT`).
- `SimulationResult`: Algorithm metadata, per-process metrics, Gantt slices, averages, CPU utilization, and throughput.
- `ProcessValidator` & `ValidationException`: Rejects empty/duplicate/reserved PIDs, negative Arrival Time or Priority, non-positive Burst Time or Time Quantum, and non-numeric input.

### Module 2: Scheduling Algorithms & Services (`scheduler`, `service`)
- `SchedulingAlgorithm` interface + `AbstractScheduler` base class for shared validation, metric calculation, and idle-time tracking.
- `FCFSScheduler`: Sorts by `(arrivalTime, inputOrder)` and executes sequentially, inserting `IDLE` slices when `currentTime < nextArrivalTime`.
- `SJFScheduler`: At `currentTime`, picks arrived process with smallest `(burstTime, arrivalTime, inputOrder)`; advances to next arrival with an `IDLE` slice if ready pool is empty.
- `PriorityScheduler`: At `currentTime`, picks arrived process with smallest `(priority, arrivalTime, inputOrder)`; advances with an `IDLE` slice when CPU is idle.
- `RoundRobinScheduler`: Uses FIFO ready queue with `timeQuantum >= 1`; enqueues newly arrived processes (`AT <= currentTime`) before re-enqueueing the preempted process.
- `SimulationService` & `ComparisonReport`: Executes single simulations or runs all 4 algorithms cleanly on defensive copies.

### Module 3: Swing GUI & AWT Visualization (`ui`, `Main`)
- `Theme`: Consistent colors, typography, and process color palette.
- `ProcessPanel`: Process CRUD (Add, Edit, Delete, Clear, Load Sample Presets) + `JTable` with row selection synced to form fields + validation feedback.
- `GanttChartPanel`: Java AWT `Graphics2D` interactive Gantt timeline with hover tooltips, click-to-highlight synchronization, `IDLE` hatched blocks, zoom/scroll support, and timeline playback controls (Step / Play / Reset).
- `MetricsPanel`: KPI summary cards (Avg WT, Avg TAT, Avg RT, CPU Util %, Throughput) and `JTable` of CT, TAT, WT, RT.
- `ComparisonChartPanel` & `ComparisonPanel`: Java AWT `Graphics2D` grouped bar chart (Avg WT, Avg TAT, Avg RT) + stacked multi-algorithm Gantt comparison + summary table highlighting optimal algorithms.
- `MainFrame` & `Main`: Integrates all modules on the Swing Event Dispatch Thread (EDT).

### Module 4: Compilation & Comprehensive Testing (`test`)
- `SchedulerTestSuite`: Pure Java 17 test suite (no external libraries) testing:
  1. FCFS basic, idle gaps (initial and mid-execution), and arrival ties.
  2. SJF non-preemptive with staggered arrivals, idle gaps, and burst/arrival ties.
  3. Priority non-preemptive with lower-number-higher-priority ordering, idle gaps, and ties.
  4. Round Robin with various quantums (`q=1`, `q=2`, `q=4`, `q > maxBT`), arrival ordering at quantum boundary, and idle CPU gaps.
  5. Mathematical invariants (`TAT = CT - AT`, `WT = TAT - BT`, `RT = firstStart - AT`, `WT >= 0`, `RT >= 0`, Gantt slice continuity).
  6. Invalid input error handling (duplicate PID, negative AT, zero/negative BT, zero/negative quantum, empty list).

