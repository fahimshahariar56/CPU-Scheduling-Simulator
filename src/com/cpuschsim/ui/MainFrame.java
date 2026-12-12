package com.cpuschsim.ui;

import com.cpuschsim.model.ProcessInput;
import com.cpuschsim.model.SimulationResult;
import com.cpuschsim.service.ComparisonReport;
import com.cpuschsim.service.SampleDataProvider;
import com.cpuschsim.service.SimulationService;
import com.cpuschsim.service.SimulationService.AlgorithmType;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;

/**
 * Primary Java Swing window coordinating process input, single-algorithm simulation,
 * interactive Gantt charts, metrics tables, and 4-algorithm comparisons.
 */
public class MainFrame extends JFrame implements ProcessPanel.SimulationListener {

    private final SimulationService simulationService = new SimulationService();
    private final ProcessPanel processPanel;
    private final GanttChartPanel ganttChartPanel = new GanttChartPanel();
    private final MetricsPanel metricsPanel = new MetricsPanel();
    private final ComparisonPanel comparisonPanel = new ComparisonPanel();
    private final JTabbedPane tabbedPane = new JTabbedPane();

    public MainFrame() {
        super("CPU Scheduling Simulator - OS Lab");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 740));
        setSize(1320, 820);
        setLocationRelativeTo(null);

        this.processPanel = new ProcessPanel(this);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 12));

        root.add(buildHeaderBar(), BorderLayout.NORTH);

        JPanel leftWrapper = new JPanel(new BorderLayout());
        leftWrapper.setOpaque(false);
        leftWrapper.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        leftWrapper.add(processPanel, BorderLayout.CENTER);
        root.add(leftWrapper, BorderLayout.WEST);

        root.add(buildWorkspaceTabs(), BorderLayout.CENTER);
        setContentPane(root);

        // Synchronize Gantt click highlight with metrics table row
        ganttChartPanel.setOnProcessSelected(metricsPanel::highlightPid);

        // Load initial OS Lab sample workload and compute dynamically on startup
        List<ProcessInput> initial = SampleDataProvider.getPreset(SampleDataProvider.Preset.STANDARD_MIX);
        processPanel.setProcesses(initial);
        onPresetLoaded(processPanel.getSelectedAlgorithm(), initial, processPanel.getTimeQuantumOrDefault());
        tabbedPane.setSelectedIndex(0);
    }

    private JPanel buildHeaderBar() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("CPU Scheduling Simulator");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_ON_DARK);
        header.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel(
                "Operating Systems Lab  |  FCFS  |  SJF (Non-preemptive)  |  Priority (Non-preemptive)  |  Round Robin");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(new java.awt.Color(148, 163, 184));
        header.add(subtitle, BorderLayout.EAST);

        return header;
    }

    private JTabbedPane buildWorkspaceTabs() {
        JPanel singleTab = new JPanel(new BorderLayout(10, 10));
        singleTab.setBackground(Theme.BG_APP);
        singleTab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        singleTab.add(ganttChartPanel, BorderLayout.NORTH);
        singleTab.add(metricsPanel, BorderLayout.CENTER);

        JPanel compareTab = new JPanel(new BorderLayout());
        compareTab.setBackground(Theme.BG_APP);
        compareTab.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        compareTab.add(comparisonPanel, BorderLayout.CENTER);

        tabbedPane.setFont(Theme.FONT_BODY_BOLD);
        tabbedPane.addTab("Simulation & Gantt Chart", singleTab);
        tabbedPane.addTab("Algorithm Comparison", compareTab);
        return tabbedPane;
    }

    @Override
    public void onRunSingle(AlgorithmType algorithm, List<ProcessInput> processes, int timeQuantum) {
        try {
            SimulationResult result = simulationService.runSingle(algorithm, processes, timeQuantum);
            ganttChartPanel.setSimulationResult(result);
            metricsPanel.setSimulationResult(result);

            int compareQuantum = algorithm == AlgorithmType.ROUND_ROBIN
                    ? timeQuantum
                    : processPanel.getTimeQuantumOrDefault();
            comparisonPanel.setComparisonReport(simulationService.compareAll(processes, compareQuantum));
            tabbedPane.setSelectedIndex(0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Simulation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onCompareAll(List<ProcessInput> processes, int timeQuantum) {
        try {
            ComparisonReport report = simulationService.compareAll(processes, timeQuantum);
            comparisonPanel.setComparisonReport(report);

            SimulationResult single = simulationService.runSingle(
                    processPanel.getSelectedAlgorithm(), processes, timeQuantum);
            ganttChartPanel.setSimulationResult(single);
            metricsPanel.setSimulationResult(single);
            tabbedPane.setSelectedIndex(1);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Comparison Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onPresetLoaded(AlgorithmType algorithm, List<ProcessInput> processes, int timeQuantum) {
        try {
            SimulationResult single = simulationService.runSingle(algorithm, processes, timeQuantum);
            ganttChartPanel.setSimulationResult(single);
            metricsPanel.setSimulationResult(single);

            ComparisonReport report = simulationService.compareAll(processes, timeQuantum);
            comparisonPanel.setComparisonReport(report);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Preset Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onProcessesCleared() {
        ganttChartPanel.clearResults();
        metricsPanel.clearResults();
        comparisonPanel.clearResults();
    }
}
