<div align="center">

<img src="docs/assets/banner.svg" alt="CPU Scheduling Simulator Banner" width="100%" />

# CPU Scheduling Simulator

**A modular Operating Systems Lab desktop application built with pure Java 17, Java Swing, and Java AWT.**

[![Java 17](https://img.shields.io/badge/Java-17%20SE-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/17/)
[![GUI Swing](https://img.shields.io/badge/GUI-Java%20Swing-007396?style=for-the-badge&logo=java&logoColor=white)](#technology-stack)
[![Graphics AWT](https://img.shields.io/badge/Charts-Java%20AWT%20Graphics2D-2563EB?style=for-the-badge)](#gantt-chart-demonstration)
[![OS Lab](https://img.shields.io/badge/Domain-Operating%20Systems%20Lab-0F172A?style=for-the-badge)](#scheduling-algorithms)
[![Automated Tests](https://img.shields.io/badge/Tests-16%20Algorithm%20%2B%2010%20GUI%20Passed-059669?style=for-the-badge)](#test-results)

<p>
  <a href="#project-overview">Overview</a> •
  <a href="#key-features">Features</a> •
  <a href="#scheduling-algorithms">Algorithms</a> •
  <a href="#application-screenshots">Screenshots</a> •
  <a href="#architecture-and-project-structure">Architecture</a> •
  <a href="#how-to-run">How to Run</a> •
  <a href="#test-results">Test Results</a>
</p>

<br />

<img src="src/image/home.png" alt="CPU Scheduling Simulator Main Dashboard" width="900" />

<p><em>CPU Scheduling Simulator Dashboard</em></p>

</div>

---

## Project Overview

The **CPU Scheduling Simulator** models, executes, visualizes, and compares four foundational CPU scheduling algorithms taught in Operating Systems courses. Every calculation—from Gantt execution slices and CPU idle intervals to per-process `CT`, `TAT`, `WT`, `RT`, and aggregate averages—is computed dynamically at runtime using an object-oriented, zero-dependency Java 17 codebase.

Additional academic and QA documentation included in this repository:
- [Implementation Plan](docs/IMPLEMENTATION_PLAN.md)
- [Automated Audit & Test Report](TEST_REPORT.md)
- [Academic OS Lab Project Report](OS_Lab_Project_Report.md)

---

## Key Features

- **Full Process Queue CRUD**: Add, edit, delete, and clear processes (`Process ID`, `Arrival Time`, `Burst Time`, `Priority`), or load four built-in Operating Systems Lab presets (`Standard OS Lab Mix`, `Idle CPU Gaps & Arrival Ties`, `Convoy Effect`, `Priority & Round Robin Showcase`).
- **Interactive Java AWT Gantt Chart**:
  - Color-coded process slices with duration labels and diagonal-hatched `IDLE` CPU intervals.
  - Hover inspector showing exact `[start -> end]`, duration, and remaining burst time.
  - Click-to-highlight synchronization across Gantt slices and the metrics table.
  - `Play`, `Pause`, `Step`, `Reset`, timeline scrubber, and `Zoom` slider.
- **Complete Scheduling Metrics**: Calculates `CT`, `TAT`, `WT`, `RT`, arithmetic averages, CPU Utilization `%`, Throughput, Total Time, and Total Idle Time.
- **Four-Algorithm Visual Comparison**: Side-by-side summary table highlighting optimal `Avg WT` and `Avg TAT`, paired with a custom Java AWT grouped bar chart and unified-axis stacked Gantt timelines.
- **Strict Input Validation**: Rejects blank/duplicate/`IDLE` PIDs, whitespace in PIDs, negative arrival/priority values, non-positive burst/quantum values, non-integer text, and empty workloads with clear error feedback.

---

## Scheduling Algorithms

All four schedulers implement a common `SchedulingAlgorithm` interface and extend `AbstractScheduler`, with deterministic tie-breaking by arrival time and submission order.

<table>
  <thead>
    <tr>
      <th>Algorithm</th>
      <th>Class</th>
      <th>Mode</th>
      <th>Selection &amp; Edge-Case Behavior</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>First-Come, First-Served (FCFS)</strong></td>
      <td><code>FCFSScheduler</code></td>
      <td>Non-preemptive</td>
      <td>Executes processes in strict <code>(arrivalTime, inputOrder)</code> order; records <code>IDLE</code> slices whenever <code>currentTime &lt; arrivalTime</code>.</td>
    </tr>
    <tr>
      <td><strong>Shortest Job First (SJF)</strong></td>
      <td><code>SJFScheduler</code></td>
      <td>Non-preemptive</td>
      <td>Selects the arrived process with minimum <code>burstTime</code>; breaks ties by earliest arrival time, then submission order.</td>
    </tr>
    <tr>
      <td><strong>Priority Scheduling</strong></td>
      <td><code>PriorityScheduler</code></td>
      <td>Non-preemptive</td>
      <td>Uses <code>0 = highest</code> priority convention; selects arrived process with smallest <code>priority</code> integer, breaking ties by arrival and order.</td>
    </tr>
    <tr>
      <td><strong>Round Robin (RR)</strong></td>
      <td><code>RoundRobinScheduler</code></td>
      <td>Preemptive</td>
      <td>Executes up to configurable <code>timeQuantum &gt;= 1</code>; finishes early when <code>remaining &lt; Q</code> and admits arrivals <code>&lt;= currentTime</code> before re-queuing preempted processes.</td>
    </tr>
  </tbody>
</table>

---

## Technology Stack

<div align="center">

<img src="https://skillicons.dev/icons?i=java" alt="Java 17" height="48" />

</div>

| Layer | Technology | Role in Project |
|---|---|---|
| **Language & Runtime** | Java 17 SE (`OpenJDK 17.0.21.1`) | Core OOP architecture, immutable models, scheduling engines, automated test suites |
| **Desktop GUI** | Java Swing (`javax.swing`) | `MainFrame`, `ProcessPanel`, `MetricsPanel`, `ComparisonPanel`, tables, sliders, and validation dialogs |
| **2D Visualization** | Java AWT (`java.awt.Graphics2D`) | Custom anti-aliased interactive Gantt charts, hatched `IDLE` patterns, grouped bar charts, and stacked comparison timelines |
| **Dependencies** | None | Pure standard library only — no external JARs, frameworks, or databases |

---

## Application Screenshots

### Interactive Simulator Walkthrough

<div align="center">

<img src="docs/assets/simulator_walkthrough.gif" alt="CPU Scheduling Simulator Walkthrough" width="880" />

<p><em>Recorded application walkthrough switching across FCFS, SJF, Priority, Round Robin, Idle/Ties, and Algorithm Comparison.</em></p>

</div>

### Gantt Chart Demonstration

The `GanttChartPanel` renders execution blocks proportionally, marks CPU idle gaps with diagonal hatching, and supports step-by-step timeline playback (`Reset`, `Step`, `Play`, `Pause`, and timeline scrubbing).

<div align="center">

<img src="docs/assets/gantt_playback.gif" alt="Interactive Gantt Chart Playback Demonstration" width="880" />

<p><em>Recorded step-by-step Gantt timeline playback on Round Robin (Q=2).</em></p>

</div>

<div align="center">

<img src="test-evidence/gui_idle_ties.png" alt="FCFS Idle CPU Gaps and Arrival Ties" width="880" />

<p><em>IDLE_AND_TIES preset illustrating hatched CPU idle intervals ([0-&gt;2], [9-&gt;10]) and deterministic arrival tie-breaking.</em></p>

</div>

### Algorithm Comparison Visualization

The **Algorithm Comparison** tab runs all four schedulers on the active workload, highlights the lowest `Avg WT` and `Avg TAT` in emerald green, and renders both a grouped bar chart and unified-axis stacked Gantt timelines.

<div align="center">

<img src="test-evidence/gui_compare_tab1.png" alt="Four-Algorithm Comparison Table and AWT Charts" width="880" />

<p><em>Four-way comparison summary table, grouped metric bar chart, and unified stacked Gantt comparison.</em></p>

</div>

<details>
<summary><strong>More Screenshots: Round Robin Simulation After Process Queue CRUD</strong></summary>

<br />

<div align="center">

<img src="test-evidence/gui_rr_tab0.png" alt="Round Robin Q=2 Simulation View" width="880" />

<p><em>Round Robin (Q=2) simulation after adding, validating, editing, and deleting processes in the queue.</em></p>

</div>

</details>

---

## Architecture and Project Structure

The codebase separates domain models, validation, scheduling algorithms, orchestration services, and Swing/AWT UI components:

```text
CPU-Scheduling-Simulator/
├── docs/
│   ├── assets/
│   │   ├── banner.svg
│   │   ├── gantt_playback.gif
│   │   └── simulator_walkthrough.gif
│   └── IMPLEMENTATION_PLAN.md
├── src/
│   ├── image/
│   │   └── home.png
│   └── com/cpuschsim/
│       ├── Main.java
│       ├── model/
│       │   ├── GanttSlice.java
│       │   ├── ProcessInput.java
│       │   ├── ProcessResult.java
│       │   └── SimulationResult.java
│       ├── scheduler/
│       │   ├── AbstractScheduler.java
│       │   ├── FCFSScheduler.java
│       │   ├── PriorityScheduler.java
│       │   ├── RoundRobinScheduler.java
│       │   ├── SJFScheduler.java
│       │   └── SchedulingAlgorithm.java
│       ├── service/
│       │   ├── ComparisonReport.java
│       │   ├── SampleDataProvider.java
│       │   └── SimulationService.java
│       ├── ui/
│       │   ├── ComparisonChartPanel.java
│       │   ├── ComparisonPanel.java
│       │   ├── GanttChartPanel.java
│       │   ├── MainFrame.java
│       │   ├── MetricsPanel.java
│       │   ├── ProcessPanel.java
│       │   └── Theme.java
│       └── validation/
│           ├── ProcessValidator.java
│           └── ValidationException.java
├── test/
│   └── com/cpuschsim/
│       ├── GuiAutomationTestSuite.java
│       └── SchedulerTestSuite.java
├── test-evidence/
│   ├── gui_compare_tab1.png
│   ├── gui_idle_ties.png
│   └── gui_rr_tab0.png
├── OS_Lab_Project_Report.md
├── TEST_REPORT.md
└── README.md
```

---

## Scheduling Metrics and Formulas

For each process $P_i$ with Arrival Time $AT_i$, Burst Time $BT_i$, First CPU Start Time $S_i$, and Completion Time $CT_i$:

| Metric | Formula | Description |
|---|---|---|
| **Turnaround Time (`TAT`)** | $TAT_i = CT_i - AT_i$ | Total elapsed time from process arrival to completion |
| **Waiting Time (`WT`)** | $WT_i = TAT_i - BT_i$ | Total time spent waiting in the ready queue |
| **Response Time (`RT`)** | $RT_i = S_i - AT_i$ | Time from arrival until first CPU allocation |
| **CPU Utilization** | $\frac{\sum BT_i}{T_{\text{total}}} \times 100\%$ | Percentage of total timeline $T_{\text{total}} = \max(CT_i)$ spent busy |
| **Throughput** | $\frac{n}{T_{\text{total}}}$ | Completed processes per unit time |

---

## Installation and Setup

### Prerequisites
- **Java Development Kit (JDK) 17** or newer (`java` and `javac` available on `PATH`).
- Desktop graphical environment (for launching Swing GUI).

### Compile Source Files (Windows PowerShell)

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName } | Set-Content sources.txt
javac --release 17 -encoding UTF-8 -d out "@sources.txt"
```

---

## How to Run

Launch the Swing GUI application after compiling:

```powershell
java -cp out com.cpuschsim.Main
```

---

## How to Run Automated Tests

Compile the test suites alongside `out` and execute both the algorithm verification suite and the automated Swing GUI suite:

```powershell
New-Item -ItemType Directory -Force -Path out-test | Out-Null
Get-ChildItem -Recurse -Filter *.java test | ForEach-Object { $_.FullName } | Set-Content test-sources.txt
javac --release 17 -encoding UTF-8 -cp out -d out-test "@test-sources.txt"

# 1. Algorithm, edge-case, and mathematical invariant suite (16 test cases)
java -cp "out;out-test" com.cpuschsim.SchedulerTestSuite

# 2. Live Swing GUI automation suite (10 GUI test cases)
java -cp "out;out-test" com.cpuschsim.GuiAutomationTestSuite test-evidence
```

---

## Test Results

All checks were executed against a clean Java 17 build (`javac --release 17 -encoding UTF-8`) with **zero failures**. Full inputs, independent expected calculations, and actual outputs are documented in [TEST_REPORT.md](TEST_REPORT.md).

| Test Suite | Cases Passed | Verified Coverage |
|---|---:|---|
| **`SchedulerTestSuite`** | **16 / 16** | FCFS, SJF, Priority, Round Robin (`Q=1, 2, 3, 100`), staggered arrivals, initial & mid-run CPU idle, arrival/burst/priority ties, single-process workloads, 100-process workload (`120 ms`), 15 invalid-input checks, and all 4 presets |
| **`GuiAutomationTestSuite`** | **10 / 10** | Startup state, preset loading, `Clear All`, process `Add`/`Update`/`Delete`, modal validation error dialogs, Round Robin simulation sync, `Reset`/`Step`/`Play`/`Pause` timeline controls, `Compare All 4`, and AWT pixel rendering |

<details>
<summary><strong>View Observed Test Suite Output Summary</strong></summary>

```text
=== CPU Scheduling Simulator: Algorithm & Math Test Suite ===
[PASS] TC-01 | FCFS Normal (All AT=0) | AvgWT=17.00, AvgTAT=27.00, AvgRT=17.00, Util=100.0%, Total=30, Idle=0
[PASS] TC-02 | FCFS Staggered + Mid Idle | AvgWT=0.33, AvgTAT=3.33, AvgRT=0.33, Util=75.0%, Total=12, Idle=3
[PASS] TC-03 | FCFS Initial Idle + Arrival Tie | AvgWT=2.00, AvgTAT=5.00, AvgRT=2.00, Util=66.7%, Total=9, Idle=3
[PASS] TC-04 | SJF Non-preemptive + Burst Tie | AvgWT=4.00, AvgTAT=8.00, AvgRT=4.00, Util=100.0%, Total=16, Idle=0
[PASS] TC-05 | SJF Equal BT & AT | AvgWT=5.00, AvgTAT=10.00, AvgRT=5.00, Util=100.0%, Total=15, Idle=0
[PASS] TC-06 | SJF Initial & Mid Idle | AvgWT=0.67, AvgTAT=3.67, AvgRT=0.67, Util=64.3%, Total=14, Idle=5
[PASS] TC-07 | Priority Staggered + Tie + Idle | AvgWT=2.00, AvgTAT=4.75, AvgRT=2.00, Util=78.6%, Total=14, Idle=3
[PASS] TC-08 | Priority Equal P & AT | AvgWT=5.00, AvgTAT=8.67, AvgRT=5.00, Util=100.0%, Total=11, Idle=0
[PASS] TC-09 | Round Robin (Q=2) Staggered | AvgWT=3.33, AvgTAT=6.33, AvgRT=1.00, Util=100.0%, Total=9, Idle=0
[PASS] TC-10 | Round Robin Q=1, Early Finish (Q=3), Q=100 | All 3 quantum variants verified
[PASS] TC-11 | Round Robin Initial & Mid Idle | AvgWT=0.00, AvgTAT=3.50, AvgRT=0.00, Util=50.0%, Total=14, Idle=7
[PASS] TC-12 | Single Process (AT=0 & AT=5) Across 4 Algos | All 4 algorithms verified
[PASS] TC-13 | 4-Arg Constructor Tie & Result Ordering | AvgWT=2.00, AvgTAT=5.00, AvgRT=2.00, Util=100.0%, Total=9, Idle=0
[PASS] TC-14 | Large Workload (100 Processes x 4 Algos) | Completed in 120 ms; burst=634
[PASS] TC-15 | Invalid Input & Error Handling (15 checks) | All 15 rejected with ValidationException
[PASS] TC-16 | All 4 Presets + ComparisonReport Optimal Checks | 4 presets x 4 algorithms verified
SUMMARY: 16/16 Algorithm & Math Test Cases PASSED.

=== CPU Scheduling Simulator: Swing GUI Automation Suite ===
[PASS] GUI-01 | Startup state & initial Gantt rendering
[PASS] GUI-02 | Preset loading & Idle/Ties Gantt rendering
[PASS] GUI-03 | Clear All synchronizes queue, metrics, and comparison
[PASS] GUI-04 | Add processes via form & queue table
[PASS] GUI-05 | Invalid input & duplicate PID error dialog handling
[PASS] GUI-06 | Edit selected process updates queue row
[PASS] GUI-07 | Delete process removes row & resets button states
[PASS] GUI-08 | Round Robin simulation & Metrics/Gantt synchronization
[PASS] GUI-09 | Interactive Gantt timeline controls (Reset/Step/Play/Pause)
[PASS] GUI-10 | Compare All 4 table & AWT bar/Gantt charts
SUMMARY: 10/10 GUI Automation Test Cases PASSED.
```

</details>

---

## Known Limitations

- **Single Priority Convention**: Priority scheduling uses `0 = highest` priority without a UI toggle for reverse priority ordering.
- **Discrete Integer Time Units**: `Arrival Time`, `Burst Time`, `Priority`, and `Time Quantum` accept whole integers up to `100,000`; decimal bursts and context-switch overhead (`CS > 0`) are not modeled.
- **Fixed Round Robin Boundary Rule**: Simultaneous arrivals at quantum expiration enter the ready queue before the re-queued preempted process.
- **Non-Preemptive SJF & Priority Scope**: Preemptive variants (SRTF and Preemptive Priority) are not yet included.
- **Manual Simulation Trigger After Edits**: Editing or adding processes updates the queue table immediately; click `Run Simulation` or `Compare All 4` to recompute views (`Clear All` clears stale results automatically).

---

## Future Improvements

- Add preemptive **Shortest Remaining Time First (SRTF)** and **Preemptive Priority** with optional **aging**.
- Support configurable **context-switch overhead** and selectable priority direction.
- Add CSV/JSON workload import and export alongside chart image export directly from the GUI.

---

## Team Members

*Developed as an Operating Systems Lab project. Add student names, IDs, and instructor details here prior to submission.*

---

## License

This repository is prepared for academic Operating Systems Lab coursework and does not currently include a `LICENSE` file. Add an open-source license (such as MIT) if distributing publicly.
