# Operating Systems Lab Project Report
## CPU Scheduling Simulator (Java 17 & Java Swing/AWT)

**Project Name:** CPU Scheduling Simulator  
**Language & Platform:** Java 17 SE (`OpenJDK 17.0.21.1`), Java Swing, Java AWT  
**External Dependencies:** None (Zero external libraries or databases)  
**Date:** December 12, 2026  

---

## Table of Contents

- [Chapter 1: Introduction](#chapter-1-introduction)
- [Chapter 2: Background and Theory](#chapter-2-background-and-theory)
- [Chapter 3: System Design](#chapter-3-system-design)
- [Chapter 4: Implementation](#chapter-4-implementation)
- [Chapter 5: Testing and Results](#chapter-5-testing-and-results)
- [Chapter 6: Discussion, Limitations and Future Work](#chapter-6-discussion-limitations-and-future-work)
- [Chapter 7: Conclusion](#chapter-7-conclusion)
- [Appendix: Required Screenshots and Diagrams Checklist](#appendix-required-screenshots-and-diagrams-checklist)

---

## Chapter 1: Introduction

### 1.1 Overview
CPU scheduling is a fundamental responsibility of an Operating System kernel. Whenever multiple processes reside in the ready queue competing for CPU execution, the short-term scheduler decides which process receives the processor next, for how long, and in what order. Understanding how scheduling policies affect waiting time, turnaround time, response time, and CPU utilization is a core objective of an undergraduate Operating Systems laboratory.

The **CPU Scheduling Simulator** is an interactive desktop application built in **Java 17**, **Java Swing**, and **Java AWT**. It models, executes, visualizes, and compares four classical CPU scheduling algorithms—**First-Come, First-Served (FCFS)**, **Shortest Job First (SJF, Non-preemptive)**, **Priority Scheduling (Non-preemptive)**, and **Round Robin (Preemptive)**—without relying on any external libraries or databases.

### 1.2 Problem Statement
Manual paper-and-pencil tracing of CPU scheduling problems often becomes error-prone when workloads involve staggered arrival times, CPU idle gaps, tie-breaking rules, or preemptive time-slicing. Students and lab evaluators benefit from a transparent simulator that:
1. Accepts dynamic process definitions (add, edit, delete, clear, and curated sample presets).
2. Computes exact scheduling metrics (`CT`, `TAT`, `WT`, `RT`, averages, CPU utilization, and throughput) dynamically at runtime.
3. Renders interactive Gantt charts showing execution slices, time boundaries, and CPU idle intervals.
4. Compares all four algorithms side by side on the same workload using structured tables and charts.

### 1.3 Objectives
- Implement FCFS, SJF (Non-preemptive), Priority (Non-preemptive), and Round Robin (Preemptive) as separate object-oriented classes behind a common `SchedulingAlgorithm` contract.
- Handle edge cases rigorously: nonzero arrival times, initial and mid-execution CPU idle intervals, arrival/burst/priority ties, single-process workloads, and invalid user inputs.
- Build a clean Java Swing interface paired with custom Java AWT `Graphics2D` visualizations (interactive Gantt timeline, grouped comparison bar chart, and unified-axis stacked Gantt comparison).
- Verify mathematical correctness and GUI reliability through independent hand calculations and automated test suites.

### 1.4 Scope
The simulator models single-core CPU scheduling with discrete integer time units (`AT >= 0`, `BT >= 1`, `Priority >= 0`, `Time Quantum >= 1`, upper bound `100,000`). Context-switch overhead is assumed to be zero, and priority follows the standard convention where a smaller integer denotes higher urgency (`0 = highest`).

---

## Chapter 2: Background and Theory

### 2.1 CPU Scheduling Concepts
In a multiprogrammed Operating System, processes transition between states (*New*, *Ready*, *Running*, *Waiting*, and *Terminated*). When the CPU becomes free or a scheduling event occurs, the **dispatcher** allocates the CPU to the process chosen by the scheduling algorithm:

- **Non-preemptive scheduling**: Once a process is allocated the CPU, it retains control until it completes its CPU burst (used in FCFS, non-preemptive SJF, and non-preemptive Priority scheduling).
- **Preemptive scheduling**: A running process may be interrupted and returned to the ready queue before its burst completes—for example, when a time quantum expires in Round Robin.
- **CPU Idle Time**: Intervals during which the ready queue is empty while waiting for the next process to arrive. Idle intervals reduce CPU utilization and must appear explicitly on the Gantt chart.

### 2.2 Scheduling Metrics and Mathematical Formulas
For a workload of $n$ processes, let process $P_i$ have Arrival Time $AT_i$, Burst Time $BT_i$, First CPU Allocation Time $S_i$, and Completion Time $CT_i$:

1. **Completion Time ($CT_i$):** The clock tick at which $P_i$ finishes execution.
2. **Turnaround Time ($TAT_i$):** Total time elapsed from submission to completion:
   $$TAT_i = CT_i - AT_i$$
3. **Waiting Time ($WT_i$):** Total time $P_i$ spent waiting in the ready queue (not executing):
   $$WT_i = TAT_i - BT_i$$
4. **Response Time ($RT_i$):** Time from submission until $P_i$ receives the CPU for the first time:
   $$RT_i = S_i - AT_i$$
   *(For non-preemptive schedulers where a process runs uninterrupted from $S_i$ to $CT_i$, $RT_i = WT_i$.)*
5. **Averages Across $n$ Processes:**
   $$\overline{WT} = \frac{1}{n}\sum_{i=1}^{n} WT_i, \qquad \overline{TAT} = \frac{1}{n}\sum_{i=1}^{n} TAT_i, \qquad \overline{RT} = \frac{1}{n}\sum_{i=1}^{n} RT_i$$
6. **Total Time ($T_{\text{total}}$), CPU Utilization, and Throughput:**
   $$T_{\text{total}} = \max_{1 \le i \le n} CT_i, \qquad \text{CPU Utilization (\%)} = \frac{\sum_{i=1}^{n} BT_i}{T_{\text{total}}} \times 100, \qquad \text{Throughput} = \frac{n}{T_{\text{total}}}$$

### 2.3 Scheduling Algorithms and Worked Examples

#### 2.3.1 First-Come, First-Served (FCFS)
Processes are executed strictly in order of arrival time $AT$. Ties are broken by original submission order (`inputOrder`).

- **Worked Example (with Idle Time & Arrival Tie):**  
  Input: $P_1(AT=3, BT=4)$, $P_2(AT=3, BT=2)$.
  - From $t=0$ to $t=3$, no process has arrived $\rightarrow$ `IDLE [0->3]`.
  - Both $P_1$ and $P_2$ arrive at $t=3$; tie broken by submission order ($P_1$ first).
  - `P1 [3->7]`: $CT=7, TAT=7-3=4, WT=4-4=0, RT=3-3=0$.
  - `P2 [7->9]`: $CT=9, TAT=9-3=6, WT=6-2=4, RT=7-3=4$.
  - $\overline{WT} = (0+4)/2 = 2.00$, $\overline{TAT} = (4+6)/2 = 5.00$, Idle $= 3$, CPU Utilization $= 6/9 \times 100 = 66.7\%$.

#### 2.3.2 Shortest Job First (SJF — Non-preemptive)
Among all processes currently in the ready pool ($AT \le t_{\text{current}}$), SJF selects the process with the smallest Burst Time $BT$. Ties are broken by earliest arrival time, then submission order.

- **Worked Example (Standard Mix):**  
  Input: $P_1(0, 7)$, $P_2(2, 4)$, $P_3(4, 1)$, $P_4(5, 4)$.
  - At $t=0$, only $P_1$ is ready $\rightarrow$ `P1 [0->7]` ($CT=7, TAT=7, WT=0, RT=0$).
  - At $t=7$, $P_2(BT=4, AT=2)$, $P_3(BT=1, AT=4)$, and $P_4(BT=4, AT=5)$ are ready. Smallest burst is $P_3$ $\rightarrow$ `P3 [7->8]` ($CT=8, TAT=4, WT=3, RT=3$).
  - At $t=8$, $P_2$ and $P_4$ tie on $BT=4$; earlier arrival $P_2$ wins $\rightarrow$ `P2 [8->12]` ($CT=12, TAT=10, WT=6, RT=6$).
  - At $t=12$, $P_4$ runs $\rightarrow$ `P4 [12->16]` ($CT=16, TAT=11, WT=7, RT=7$).
  - $\overline{WT} = (0+6+3+7)/4 = 4.00$, $\overline{TAT} = (7+10+4+11)/4 = 8.00$.

#### 2.3.3 Priority Scheduling (Non-preemptive)
Each process has a non-negative integer priority where **lower values indicate higher priority** (`0 = highest`). Among arrived processes, the scheduler selects the smallest priority integer, breaking ties by earliest arrival time and then submission order.

- **Worked Example (with Tie & Idle Gap):**  
  Input: $P_1(AT=0, BT=4, P=2)$, $P_2(1, 3, 1)$, $P_3(2, 2, 1)$, $P_4(12, 2, 0)$.
  - At $t=0$, only $P_1$ is ready $\rightarrow$ `P1 [0->4]` ($CT=4, TAT=4, WT=0$).
  - At $t=4$, $P_2(P=1, AT=1)$ and $P_3(P=1, AT=2)$ tie on priority; $P_2$ arrived earlier $\rightarrow$ `P2 [4->7]` ($CT=7, TAT=6, WT=3$).
  - At $t=7$, `P3 [7->9]` ($CT=9, TAT=7, WT=5$).
  - From $t=9$ to $t=12$, ready pool is empty $\rightarrow$ `IDLE [9->12]`.
  - At $t=12$, `P4 [12->14]` ($CT=14, TAT=2, WT=0$).
  - $\overline{WT} = (0+3+5+0)/4 = 2.00$, $\overline{TAT} = (4+6+7+2)/4 = 4.75$.

#### 2.3.4 Round Robin (Preemptive)
Round Robin maintains a FIFO ready queue and allocates the CPU for at most one **Time Quantum** $Q \ge 1$ per turn. If a process finishes early ($rem < Q$), the CPU immediately switches to the next ready process. Following standard OS textbook convention, processes arriving up to the end of a slice ($AT \le t_{\text{current}}$) are enqueued before a preempted process is re-appended to the tail.

- **Worked Example ($Q = 2$):**  
  Input: $P_1(AT=0, BT=5)$, $P_2(AT=1, BT=3)$, $P_3(AT=2, BT=1)$.
  - $t=0$: Queue `[P1]` $\rightarrow$ `P1 [0->2]` ($rem=3$). Arrivals $\le 2$: $P_2, P_3$. Re-queue $P_1$ $\rightarrow$ `[P2, P3, P1]`.
  - $t=2$: `P2 [2->4]` ($rem=1$). Queue $\rightarrow$ `[P3, P1, P2]`.
  - $t=4$: `P3 [4->5]` ($rem=0, CT=5$). Queue $\rightarrow$ `[P1, P2]`.
  - $t=5$: `P1 [5->7]` ($rem=1$). Queue $\rightarrow$ `[P2, P1]`.
  - $t=7$: `P2 [7->8]` ($rem=0, CT=8$). Queue $\rightarrow$ `[P1]`.
  - $t=8$: `P1 [8->9]` ($rem=0, CT=9$).
  - Metrics: $P_1(CT=9, TAT=9, WT=4, RT=0)$, $P_2(CT=8, TAT=7, WT=4, RT=1)$, $P_3(CT=5, TAT=3, WT=2, RT=2)$.
  - $\overline{WT} = 10/3 = 3.33$, $\overline{TAT} = 19/3 = 6.33$, $\overline{RT} = (0+1+2)/3 = 1.00$.

---

## Chapter 3: System Design

### 3.1 Modular Architecture
The application follows a layered Object-Oriented architecture divided into five packages under `com.cpuschsim`:

1. **`model`**: Immutable data transfer and metric domain objects (`ProcessInput`, `GanttSlice`, `ProcessResult`, `SimulationResult`).
2. **`validation`**: Strict form and list validation (`ProcessValidator`, `ValidationException`).
3. **`scheduler`**: Algorithm abstraction (`SchedulingAlgorithm`, `AbstractScheduler`) and one concrete class per algorithm (`FCFSScheduler`, `SJFScheduler`, `PriorityScheduler`, `RoundRobinScheduler`).
4. **`service`**: Application orchestration (`SimulationService`, `ComparisonReport`, `SampleDataProvider`).
5. **`ui`**: Presentation layer built with Java Swing components and custom Java AWT `Graphics2D` charts (`MainFrame`, `ProcessPanel`, `GanttChartPanel`, `MetricsPanel`, `ComparisonPanel`, `ComparisonChartPanel`, `Theme`).

```mermaid
flowchart LR
    UI["Swing UI Layer (MainFrame, ProcessPanel)"] --> VAL["Validation (ProcessValidator)"]
    UI --> SVC["Service Layer (SimulationService)"]
    SVC --> ALG["SchedulingAlgorithm Interface"]
    ALG --> FCFS["FCFSScheduler"]
    ALG --> SJF["SJFScheduler"]
    ALG --> PRIO["PriorityScheduler"]
    ALG --> RR["RoundRobinScheduler"]
    FCFS --> MOD["Immutable Models (SimulationResult, GanttSlice)"]
    SJF --> MOD
    PRIO --> MOD
    RR --> MOD
    MOD --> VIZ["AWT & Swing Views (GanttChartPanel, MetricsPanel, ComparisonPanel)"]
```

### 3.2 Class Hierarchy and Responsibilities

```mermaid
classDiagram
    class SchedulingAlgorithm {
        <<interface>>
        +getName() String
        +getShortName() String
        +isPreemptive() boolean
        +schedule(List~ProcessInput~) SimulationResult
    }
    class AbstractScheduler {
        <<abstract>>
        #BY_ARRIVAL_THEN_ORDER Comparator
        #prepareSortedProcesses(List~ProcessInput~) List~ProcessInput~
        #runNonPreemptiveReadyPool(List~ProcessInput~, Comparator) SimulationResult
    }
    class FCFSScheduler
    class SJFScheduler
    class PriorityScheduler
    class RoundRobinScheduler {
        -int timeQuantum
    }
    SchedulingAlgorithm <|.. AbstractScheduler
    AbstractScheduler <|-- FCFSScheduler
    AbstractScheduler <|-- SJFScheduler
    AbstractScheduler <|-- PriorityScheduler
    AbstractScheduler <|-- RoundRobinScheduler
```

### 3.3 Key Design Decisions
- **Mathematical Consistency by Construction**: `ProcessResult` computes `turnaroundTime = completionTime - arrivalTime`, `waitingTime = turnaroundTime - burstTime`, and `responseTime = firstStartTime - arrivalTime` inside its constructor, preventing callers from setting inconsistent metric fields. `SimulationResult` derives all averages, total time, idle time, CPU utilization, and throughput directly from `processResults` and `ganttSlices`.
- **Deterministic Tie-Breaking**: `AbstractScheduler` normalizes submission order when callers omit distinct `inputOrder` values and enforces consistent tie-breaking via `BY_ARRIVAL_THEN_ORDER`.
- **Synchronized Two-Tab Workspace**: `MainFrame` keeps both the single-algorithm simulation view and the 4-way comparison view synchronized whenever a simulation, comparison, preset load, or `Clear All` event occurs.

---

## Chapter 4: Implementation

### 4.1 Directory Structure
The project source tree under `d:\CPU-Scheduling-Simulator` is organized as follows:

- `src/com/cpuschsim/Main.java` — Launches `MainFrame` on the Swing Event Dispatch Thread (EDT) with the system Look & Feel.
- `src/com/cpuschsim/model/` — `ProcessInput.java`, `GanttSlice.java`, `ProcessResult.java`, `SimulationResult.java`.
- `src/com/cpuschsim/validation/` — `ProcessValidator.java`, `ValidationException.java`.
- `src/com/cpuschsim/scheduler/` — `SchedulingAlgorithm.java`, `AbstractScheduler.java`, `FCFSScheduler.java`, `SJFScheduler.java`, `PriorityScheduler.java`, `RoundRobinScheduler.java`.
- `src/com/cpuschsim/service/` — `SimulationService.java`, `ComparisonReport.java`, `SampleDataProvider.java`.
- `src/com/cpuschsim/ui/` — `Theme.java`, `ProcessPanel.java`, `GanttChartPanel.java`, `MetricsPanel.java`, `ComparisonPanel.java`, `ComparisonChartPanel.java`, `MainFrame.java`.
- `test/com/cpuschsim/` — `SchedulerTestSuite.java`, `GuiAutomationTestSuite.java`.

### 4.2 Domain Models and Validation
`ProcessInput` enforces non-empty PIDs (rejecting the reserved word `"IDLE"`), `arrivalTime >= 0`, `burstTime >= 1`, and `priority >= 0`. `ProcessValidator` additionally enforces maximum PID length (`16`), prohibits whitespace inside PIDs, prevents case-insensitive duplicate PIDs, caps numeric inputs at `100,000`, and throws `ValidationException` with clear user-facing messages.

### 4.3 Scheduling Algorithm Implementation

#### Shared Non-Preemptive Ready-Pool Engine (`AbstractScheduler.java`)
Both `SJFScheduler` and `PriorityScheduler` delegate to `runNonPreemptiveReadyPool`, differing only in the selection `Comparator` passed to it:

```java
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
```

#### Round Robin Preemptive Loop (`RoundRobinScheduler.java`)
`RoundRobinScheduler` tracks `remainingBurst[]`, `firstStart[]`, and `completionTime[]` using an `ArrayDeque<Integer>` ready queue:

```java
int execDuration = Math.min(timeQuantum, remainingBurst[idx]);
int sliceEnd = currentTime + execDuration;
remainingBurst[idx] -= execDuration;

slices.add(new GanttSlice(proc.getPid(), false, currentTime, sliceEnd, remainingBurst[idx]));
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
```

### 4.4 Java Swing GUI and AWT Visualizations
- **`ProcessPanel`**: Provides form inputs (`PID`, `Arrival Time`, `Burst Time`, `Priority`), `Add` / `Update` / `Delete` / `New` buttons, a `JTable` queue synced with form fields, preset loading (`SampleDataProvider.Preset`), `Clear All`, algorithm selector, `Time Quantum` field, `Run Simulation`, and `Compare All 4`.
- **`GanttChartPanel`**: Custom `JPanel` (`GanttCanvas`) using `Graphics2D` with anti-aliasing to render rounded colored process blocks, diagonal-hatched `IDLE` blocks, boundary ticks, PID color legend, hover inspector readout, click-to-highlight synchronization with `MetricsPanel`, zoom slider, and `Play`/`Pause`/`Step`/`Reset` timeline scrubber.
- **`MetricsPanel`**: Displays five KPI cards (`Avg Waiting Time`, `Avg Turnaround Time`, `Avg Response Time`, `CPU Utilization`, `Throughput`) and the per-process `CT`, `TAT`, `WT`, `RT` table.
- **`ComparisonPanel` & `ComparisonChartPanel`**: Runs all four algorithms via `SimulationService.compareAll`, highlights the optimal `Avg WT` and `Avg TAT` cells in green, and draws an AWT `Graphics2D` grouped bar chart alongside a unified-axis stacked Gantt comparison.

---

## Chapter 5: Testing and Results

### 5.1 Testing Methodology
Testing was performed at two automated levels plus visual screenshot verification:
1. **`SchedulerTestSuite` (16 Test Groups):** Automated Java assertions comparing scheduler outputs against independently hand-calculated expected values and checking mathematical invariants on every run.
2. **`GuiAutomationTestSuite` (10 GUI Scenarios):** Automated Swing EDT execution driving `MainFrame` controls, intercepting modal validation dialogs, inspecting table/slider state, verifying painted AWT bar pixels, and capturing window screenshots in `test-evidence/`.

### 5.2 Automated Algorithm Test Cases and Independent Verification

| Case ID | Algorithm & Scenario | Input Workload (`PID(AT, BT, P)`) | Expected Output (Independent Hand Calculation) | Actual Output (Observed) | Status |
|---|---|---|---|---|---|
| **TC-01** | FCFS Normal (All `AT=0`) | `P1(0,24,3)`, `P2(0,3,1)`, `P3(0,3,2)` | Gantt `P1[0->24], P2[24->27], P3[27->30]`; `AvgWT=17.00`, `AvgTAT=27.00`, `AvgRT=17.00`, `Util=100.0%` | `AvgWT=17.00, AvgTAT=27.00, AvgRT=17.00, Util=100.0%, Total=30, Idle=0` | **PASS** |
| **TC-02** | FCFS Staggered + Mid Idle | `P1(2,4,1)`, `P2(0,3,2)`, `P3(10,2,0)` | Gantt `P2[0->3], P1[3->7], IDLE[7->10], P3[10->12]`; `AvgWT=0.33`, `AvgTAT=3.33`, `Idle=3`, `Util=75.0%` | `AvgWT=0.33, AvgTAT=3.33, AvgRT=0.33, Util=75.0%, Total=12, Idle=3` | **PASS** |
| **TC-04** | SJF Non-preemptive + Burst Tie | `P1(0,7,2)`, `P2(2,4,1)`, `P3(4,1,3)`, `P4(5,4,2)` | Gantt `P1[0->7], P3[7->8], P2[8->12], P4[12->16]`; `AvgWT=4.00`, `AvgTAT=8.00`, `Util=100.0%` | `AvgWT=4.00, AvgTAT=8.00, AvgRT=4.00, Util=100.0%, Total=16, Idle=0` | **PASS** |
| **TC-06** | SJF Initial & Mid Idle | `P1(2,3,1)`, `P2(8,2,1)`, `P3(8,4,1)` | Gantt `IDLE[0->2], P1[2->5], IDLE[5->8], P2[8->10], P3[10->14]`; `Idle=5`, `Util=64.3%` | `AvgWT=0.67, AvgTAT=3.67, AvgRT=0.67, Util=64.3%, Total=14, Idle=5` | **PASS** |
| **TC-07** | Priority Staggered + Tie + Idle | `P1(0,4,2)`, `P2(1,3,1)`, `P3(2,2,1)`, `P4(12,2,0)` | Gantt `P1[0->4], P2[4->7], P3[7->9], IDLE[9->12], P4[12->14]`; `AvgWT=2.00`, `AvgTAT=4.75`, `Idle=3` | `AvgWT=2.00, AvgTAT=4.75, AvgRT=2.00, Util=78.6%, Total=14, Idle=3` | **PASS** |
| **TC-09** | Round Robin (`Q=2`) Staggered | `P1(0,5,1)`, `P2(1,3,1)`, `P3(2,1,1)` | Gantt `P1[0->2], P2[2->4], P3[4->5], P1[5->7], P2[7->8], P1[8->9]`; `AvgWT=3.33`, `AvgTAT=6.33`, `AvgRT=1.00` | `AvgWT=3.33, AvgTAT=6.33, AvgRT=1.00, Util=100.0%, Total=9, Idle=0` | **PASS** |
| **TC-11** | Round Robin Initial & Mid Idle (`Q=2`) | `P1(2,3,1)`, `P2(10,4,1)` | Gantt `IDLE[0->2], P1[2->4], P1[4->5], IDLE[5->10], P2[10->12], P2[12->14]`; `Idle=7`, `Util=50.0%` | `AvgWT=0.00, AvgTAT=3.50, AvgRT=0.00, Util=50.0%, Total=14, Idle=7` | **PASS** |
| **TC-14** | Large Workload (100 Processes x 4 Algos) | 100 generated processes (`totalBurst=634`) | All 4 complete `< 2s`, `count=100`, `burst=634`, all invariants hold | Completed in `120 ms`; `burst=634`, all invariants verified | **PASS** |
| **TC-15** | Invalid Inputs (15 validation checks) | Blank/space/`IDLE`/duplicate PID, negative values, `BT=0`, `Q<=0`, non-numeric, `>100000`, empty list | All 15 rejected with `ValidationException` | All 15 rejected with `ValidationException` | **PASS** |

*All 16 algorithm test cases (`TC-01` through `TC-16`) and all 10 GUI automation test cases (`GUI-01` through `GUI-10`) passed in clean execution (`javac --release 17 -encoding UTF-8`). Complete per-case logs are archived in [TEST_REPORT.md](file:///d:/CPU-Scheduling-Simulator/TEST_REPORT.md).*

### 5.3 Four-Algorithm Comparison Results

For the GUI end-to-end edited workload (`P1(AT=0, BT=5, P=2)`, `P2(AT=1, BT=6, P=1)`, `Q=2`), the four algorithms produced the following comparison metrics (captured in `test-evidence/gui_compare_tab1.png`):

| Algorithm | Avg WT | Avg TAT | Avg RT | CPU Util (%) | Throughput | Total Time | Idle Time |
|---|---:|---:|---:|---:|---:|---:|---:|
| First-Come, First-Served (FCFS) | **2.00** | **7.50** | 2.00 | 100.0% | 0.182 | 11 | 0 |
| Shortest Job First (SJF - Non-preemptive) | **2.00** | **7.50** | 2.00 | 100.0% | 0.182 | 11 | 0 |
| Priority Scheduling (Non-preemptive) | **2.00** | **7.50** | 2.00 | 100.0% | 0.182 | 11 | 0 |
| Round Robin (Preemptive, Q=2) | 4.00 | 9.50 | **0.50** | 100.0% | 0.182 | 11 | 0 |

```mermaid
xychart-beta
    title "Comparison on P1(0,5) and P2(1,6) Workload"
    x-axis ["FCFS", "SJF", "Priority", "RR (Q=2)"]
    y-axis "Time Units" 0 --> 10
    bar [2.0, 2.0, 2.0, 4.0]
    bar [7.5, 7.5, 7.5, 9.5]
    bar [2.0, 2.0, 2.0, 0.5]
```
*(Series order: Avg WT, Avg TAT, Avg RT.)*

### 5.4 GUI Screenshots from Automated Execution

#### Figure 5.1: Idle CPU Intervals and Arrival Ties (`IDLE_AND_TIES` Preset, FCFS)
![FCFS Idle CPU and Arrival Ties](test-evidence/gui_idle_ties.png)

#### Figure 5.2: Round Robin (`Q=2`) Simulation After Add, Edit, and Delete Operations
![Round Robin Simulation and Gantt Chart](test-evidence/gui_rr_tab0.png)

#### Figure 5.3: Four-Algorithm Comparison Summary, Grouped Bar Chart, and Stacked Gantt Timeline
![Algorithm Comparison Tab](test-evidence/gui_compare_tab1.png)

### 5.5 Bugs Identified and Fixed During Testing
1. **`ProcessPanel.updateProcess` JTable Selection Crash (caught by `GUI-06`):** `fireTableDataChanged()` cleared the `JTable` selection and reset `selectedRowIndex = -1` immediately before `setRowSelectionInterval(selectedRowIndex, selectedRowIndex)`, causing an `IllegalArgumentException`. Fixed by caching `targetRow` before `fireTableRowsUpdated(targetRow, targetRow)` and restoring selection safely.
2. **Windows Encoding Mojibake (`â€”`, `â€¢`):** Non-ASCII characters in source literals broke under Windows default `javac` codepage. Replaced with pure ASCII (`-`, `|`) across all Java files and added `-encoding UTF-8` to `README.md`.
3. **Comparison Chart Label Overlap & Row Clipping:** Long algorithm names (`Priority`, `RR (Q=...)`) overlapped stacked Gantt tracks and truncated in the summary table. Fixed with dynamic label width measurement, explicit table column widths, and compact chart spacing.
4. **Gantt Playback & Large-Burst Rendering Guards:** Added `updatingSlider` guard, restricted hover hitboxes to visible slices during playback, reset horizontal scroll position on new runs, capped canvas width at `4200px`, and handled legend overflow.

---

## Chapter 6: Discussion, Limitations and Future Work

### 6.1 Comparative Observations
- **Convoy Effect vs. Shortest Job First**: When a long CPU-bound job arrives before short jobs (`TC-01` / `CONVOY_EFFECT`), FCFS forces short jobs to wait behind the long job, inflating $\overline{WT}$. Non-preemptive SJF minimizes average waiting time among non-preemptive policies once processes have arrived.
- **Response Time Advantage of Round Robin**: As observed in `GUI-10` (Figure 5.3), Round Robin (`Q=2`) achieved the lowest average response time ($\overline{RT} = 0.50$) because $P_2$ received the CPU at $t=2$, whereas FCFS, SJF, and Priority delayed $P_2$ until $t=5$ ($\overline{RT} = 2.00$). The trade-off is higher $\overline{WT}$ (`4.00` vs. `2.00`) due to time-slicing.
- **CPU Utilization Impact of Idle Gaps**: In `IDLE_AND_TIES` (Figure 5.1), 3 ticks of idle time out of 17 total ticks reduced CPU utilization to `82.4%`.

### 6.2 Genuine Limitations
1. **Single Priority Convention**: Priority scheduling uses `0 = highest` only; reverse convention (higher integer = higher priority) is not configurable.
2. **Integer Time Model & Zero Context-Switch Cost**: Arrival times, burst times, priorities, and quantums are discrete whole integers capped at `100,000`; fractional bursts and context-switch overhead (`CS > 0`) are not modeled.
3. **Fixed Round Robin Boundary Rule**: Simultaneous arrival at exact quantum expiration always enters the ready queue before the preempted running process.
4. **Non-Preemptive SJF & Priority Only**: Preemptive variants (SRTF and Preemptive Priority) are outside the current four-algorithm scope.
5. **Manual Re-Run on Queue Edits**: Modifying rows updates the queue table immediately; users must click `Run Simulation` or `Compare All 4` to recompute charts (clearing all rows resets results automatically).
6. **Pointer-Motion Verification Scope**: Automated GUI tests verified button clicks, dialog errors, table updates, sliders, and AWT pixel rendering; mouse-hover tooltips and click-to-highlight pointer motion were verified by code review and visual screenshot inspection.

### 6.3 Future Work
- Add preemptive **Shortest Remaining Time First (SRTF)** and **Preemptive Priority** with optional **aging** to prevent starvation.
- Support configurable **context-switch overhead** and selectable priority ordering (`lower = higher` vs. `higher = higher`).
- Add CSV/JSON workload import/export and PNG/PDF report export directly from the GUI.

---

## Chapter 7: Conclusion

The **CPU Scheduling Simulator** successfully fulfills all functional and educational requirements for an Operating Systems Laboratory project. Implemented in modular Java 17 using pure Java Swing and Java AWT, it accurately executes FCFS, SJF (Non-preemptive), Priority Scheduling (Non-preemptive), and Round Robin (Preemptive) while handling arrival times, CPU idle intervals, deterministic tie-breaking, and invalid input validation. Independent mathematical verification (`16/16` passing algorithm test groups) and automated Swing GUI verification (`10/10` passing GUI test cases) confirm both calculation accuracy and interface reliability.

---

## Appendix: Required Screenshots and Diagrams Checklist

The following screenshots and diagrams are required for the final academic submission package:

### A. Captured GUI Screenshots (Already Generated in `test-evidence/`)
1. **Main Simulation Window — Idle CPU & Ties (`test-evidence/gui_idle_ties.png`)**: Shows `IDLE` hatched Gantt blocks, time markers, KPI cards, and `CT/TAT/WT/RT` table.
2. **Round Robin Preemptive Execution (`test-evidence/gui_rr_tab0.png`)**: Shows quantum-sliced Gantt blocks, timeline playback controls, and updated queue/metrics after CRUD edits.
3. **Four-Algorithm Comparison View (`test-evidence/gui_compare_tab1.png`)**: Shows the comparison summary table with optimal green highlights, grouped bar chart (`Avg WT`, `Avg TAT`, `Avg RT`), and unified-axis stacked Gantt timelines.

### B. Recommended Additional Screenshots / Diagrams for Submission Printout
4. **Input Validation Error Dialog Screenshot** *(optional live capture)*: Screenshot showing the modal `"Invalid Input"` `JOptionPane` dialog triggered by `BT = 0` or duplicate PID.
5. **Hover Inspector & Click-to-Highlight Screenshot** *(optional live capture)*: Screenshot showing a clicked process slice highlighted across both `GanttChartPanel` and `MetricsPanel`.
6. **System Architecture Block Diagram** *(included in Chapter 3 via Mermaid)*: Illustrating `UI -> Validation -> Service -> Scheduler -> Model -> Visualization`.
7. **Scheduler Class Inheritance Diagram** *(included in Chapter 3 via Mermaid)*: Illustrating `SchedulingAlgorithm`, `AbstractScheduler`, and the four concrete scheduler classes.
8. **Comparison Bar Chart Diagram** *(included in Chapter 5 via Mermaid `xychart-beta` and `gui_compare_tab1.png`)*.

