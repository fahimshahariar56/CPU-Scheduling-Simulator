package com.cpuschsim.ui;

import com.cpuschsim.model.ProcessInput;
import com.cpuschsim.service.SampleDataProvider;
import com.cpuschsim.service.SimulationService.AlgorithmType;
import com.cpuschsim.validation.ProcessValidator;
import com.cpuschsim.validation.ValidationException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Left-hand control panel for adding, editing, deleting processes, loading OS lab
 * presets, selecting the scheduling algorithm, and launching simulations.
 */
public class ProcessPanel extends JPanel {

    /**
     * Listener notified when the user triggers single simulation or 4-way comparison.
     */
    public interface SimulationListener {
        void onRunSingle(AlgorithmType algorithm, List<ProcessInput> processes, int timeQuantum);

        void onCompareAll(List<ProcessInput> processes, int timeQuantum);

        void onPresetLoaded(AlgorithmType algorithm, List<ProcessInput> processes, int timeQuantum);

        void onProcessesCleared();
    }

    private final List<ProcessInput> processes = new ArrayList<>();
    private final ProcessTableModel tableModel = new ProcessTableModel();
    private final JTable processTable = new JTable(tableModel);

    private final JTextField pidField = new JTextField(8);
    private final JTextField arrivalField = new JTextField(8);
    private final JTextField burstField = new JTextField(8);
    private final JTextField priorityField = new JTextField(8);

    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton clearFormButton = new JButton("New");

    private final JComboBox<SampleDataProvider.Preset> presetCombo =
            new JComboBox<>(SampleDataProvider.Preset.values());
    private final JButton loadPresetButton = new JButton("Load Preset");
    private final JButton clearAllButton = new JButton("Clear All");

    private final JComboBox<AlgorithmType> algorithmCombo =
            new JComboBox<>(AlgorithmType.values());
    private final JTextField quantumField = new JTextField("2", 6);

    private final JButton runButton = new JButton("Run Simulation");
    private final JButton compareButton = new JButton("Compare All 4");
    private final JLabel statusLabel = new JLabel(" ");

    private final SimulationListener listener;
    private int selectedRowIndex = -1;

    public ProcessPanel(SimulationListener listener) {
        this.listener = listener;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.BG_APP);
        setPreferredSize(new Dimension(370, 720));

        add(buildFormCard());
        add(Box.createVerticalStrut(10));
        add(buildTableCard());
        add(Box.createVerticalStrut(10));
        add(buildControlCard());

        wireEvents();
        updateActionStates();
        suggestNextPid();
    }

    private JPanel buildFormCard() {
        JPanel card = Theme.createCardPanel();
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));

        JLabel title = new JLabel("Process Definition");
        title.setFont(Theme.FONT_CARD_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(form, gbc, 0, "Process ID:", pidField, "e.g., P1");
        addFormRow(form, gbc, 1, "Arrival Time:", arrivalField, ">= 0");
        addFormRow(form, gbc, 2, "Burst Time:", burstField, ">= 1");
        addFormRow(form, gbc, 3, "Priority:", priorityField, "0 = highest");

        card.add(form, BorderLayout.CENTER);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttonBar.setOpaque(false);
        styleButton(addButton, Theme.ACCENT_BLUE, Color.WHITE);
        styleButton(updateButton, Theme.ACCENT_TEAL, Color.WHITE);
        styleButton(deleteButton, Theme.ACCENT_RED, Color.WHITE);
        styleButton(clearFormButton, Theme.BG_TABLE_HEADER, Theme.TEXT_PRIMARY);

        buttonBar.add(addButton);
        buttonBar.add(updateButton);
        buttonBar.add(deleteButton);
        buttonBar.add(clearFormButton);

        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setOpaque(false);
        south.add(buttonBar, BorderLayout.NORTH);

        statusLabel.setFont(Theme.FONT_SUBTITLE);
        statusLabel.setForeground(Theme.ACCENT_RED);
        statusLabel.setPreferredSize(new Dimension(330, 18));
        south.add(statusLabel, BorderLayout.SOUTH);

        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    private void addFormRow(
            JPanel form,
            GridBagConstraints gbc,
            int row,
            String labelText,
            JTextField field,
            String hintText) {
        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0.0;
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_BODY_BOLD);
        label.setForeground(Theme.TEXT_PRIMARY);
        form.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        field.setFont(Theme.FONT_BODY);
        form.add(field, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        JLabel hint = new JLabel(hintText);
        hint.setFont(Theme.FONT_SUBTITLE);
        hint.setForeground(Theme.TEXT_SECONDARY);
        form.add(hint, gbc);
    }

    private JPanel buildTableCard() {
        JPanel card = Theme.createCardPanel();

        JPanel header = new JPanel(new BorderLayout(6, 6));
        header.setOpaque(false);
        JLabel title = new JLabel("Process Queue");
        title.setFont(Theme.FONT_CARD_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        styleButton(clearAllButton, Theme.BG_TABLE_HEADER, Theme.TEXT_PRIMARY);
        header.add(clearAllButton, BorderLayout.EAST);

        JPanel presetBar = new JPanel(new BorderLayout(6, 0));
        presetBar.setOpaque(false);
        presetCombo.setFont(Theme.FONT_SUBTITLE);
        styleButton(loadPresetButton, Theme.BG_TABLE_HEADER, Theme.TEXT_PRIMARY);
        presetBar.add(presetCombo, BorderLayout.CENTER);
        presetBar.add(loadPresetButton, BorderLayout.EAST);

        JPanel northWrapper = new JPanel(new BorderLayout(0, 6));
        northWrapper.setOpaque(false);
        northWrapper.add(header, BorderLayout.NORTH);
        northWrapper.add(presetBar, BorderLayout.SOUTH);
        card.add(northWrapper, BorderLayout.NORTH);

        processTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        processTable.setRowHeight(26);
        processTable.setFont(Theme.FONT_BODY);
        processTable.getTableHeader().setFont(Theme.FONT_BODY_BOLD);
        processTable.getTableHeader().setBackground(Theme.BG_TABLE_HEADER);
        processTable.setFillsViewportHeight(true);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int c = 1; c < processTable.getColumnCount(); c++) {
            processTable.getColumnModel().getColumn(c).setCellRenderer(centerRenderer);
        }
        processTable.getColumnModel().getColumn(0).setCellRenderer(new PidBadgeRenderer());

        JScrollPane scrollPane = new JScrollPane(processTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildControlCard() {
        JPanel card = Theme.createCardPanel();
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 175));

        JLabel title = new JLabel("Scheduler Configuration");
        title.setFont(Theme.FONT_CARD_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel algLabel = new JLabel("Algorithm:");
        algLabel.setFont(Theme.FONT_BODY_BOLD);
        grid.add(algLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        algorithmCombo.setFont(Theme.FONT_BODY);
        grid.add(algorithmCombo, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel qLabel = new JLabel("Time Quantum:");
        qLabel.setFont(Theme.FONT_BODY_BOLD);
        grid.add(qLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        quantumField.setFont(Theme.FONT_BODY);
        quantumField.setToolTipText("Used by Round Robin (and Compare All 4). Must be >= 1.");
        grid.add(quantumField, gbc);

        card.add(grid, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        styleButton(runButton, Theme.ACCENT_BLUE, Color.WHITE);
        styleButton(compareButton, Theme.ACCENT_EMERALD, Color.WHITE);
        actions.add(runButton);
        actions.add(compareButton);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private void wireEvents() {
        addButton.addActionListener(e -> addProcess());
        updateButton.addActionListener(e -> updateProcess());
        deleteButton.addActionListener(e -> deleteProcess());
        clearFormButton.addActionListener(e -> clearFormSelection());

        loadPresetButton.addActionListener(e -> {
            SampleDataProvider.Preset preset =
                    (SampleDataProvider.Preset) presetCombo.getSelectedItem();
            if (preset != null) {
                setProcesses(SampleDataProvider.getPreset(preset));
                listener.onPresetLoaded(
                        getSelectedAlgorithm(),
                        getProcesses(),
                        getTimeQuantumOrDefault());
            }
        });

        clearAllButton.addActionListener(e -> {
            processes.clear();
            tableModel.fireTableDataChanged();
            clearFormSelection();
            statusLabel.setText("Process list cleared.");
            statusLabel.setForeground(Theme.TEXT_SECONDARY);
            listener.onProcessesCleared();
        });

        processTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = processTable.getSelectedRow();
                if (row >= 0 && row < processes.size()) {
                    selectedRowIndex = row;
                    ProcessInput p = processes.get(row);
                    pidField.setText(p.getPid());
                    arrivalField.setText(String.valueOf(p.getArrivalTime()));
                    burstField.setText(String.valueOf(p.getBurstTime()));
                    priorityField.setText(String.valueOf(p.getPriority()));
                    clearErrorStatus();
                } else {
                    selectedRowIndex = -1;
                }
                updateActionStates();
            }
        });

        algorithmCombo.addActionListener(e -> updateQuantumState());

        runButton.addActionListener(e -> triggerSingleRun());
        compareButton.addActionListener(e -> triggerCompareRun());
    }

    private void addProcess() {
        try {
            ProcessInput validated = ProcessValidator.parseAndValidate(
                    pidField.getText(),
                    arrivalField.getText(),
                    burstField.getText(),
                    priorityField.getText(),
                    processes,
                    -1);
            processes.add(validated.withInputOrder(processes.size()));
            tableModel.fireTableDataChanged();
            clearFormSelection();
            suggestNextPid();
            clearErrorStatus();
        } catch (ValidationException ex) {
            showValidationError(ex.getMessage());
        }
    }

    private void updateProcess() {
        int targetRow = selectedRowIndex;
        if (targetRow < 0 || targetRow >= processes.size()) {
            return;
        }
        try {
            ProcessInput validated = ProcessValidator.parseAndValidate(
                    pidField.getText(),
                    arrivalField.getText(),
                    burstField.getText(),
                    priorityField.getText(),
                    processes,
                    targetRow);
            processes.set(targetRow, validated.withInputOrder(targetRow));
            tableModel.fireTableRowsUpdated(targetRow, targetRow);
            processTable.setRowSelectionInterval(targetRow, targetRow);
            selectedRowIndex = targetRow;
            updateActionStates();
            clearErrorStatus();
        } catch (ValidationException ex) {
            showValidationError(ex.getMessage());
        }
    }

    private void deleteProcess() {
        if (selectedRowIndex < 0 || selectedRowIndex >= processes.size()) {
            return;
        }
        processes.remove(selectedRowIndex);
        reindexOrder();
        tableModel.fireTableDataChanged();
        clearFormSelection();
        suggestNextPid();
        clearErrorStatus();
    }

    private void reindexOrder() {
        for (int i = 0; i < processes.size(); i++) {
            processes.set(i, processes.get(i).withInputOrder(i));
        }
    }

    private void clearFormSelection() {
        selectedRowIndex = -1;
        processTable.clearSelection();
        arrivalField.setText("0");
        burstField.setText("");
        priorityField.setText("1");
        suggestNextPid();
        updateActionStates();
    }

    private void suggestNextPid() {
        int candidate = processes.size() + 1;
        while (pidExists("P" + candidate)) {
            candidate++;
        }
        pidField.setText("P" + candidate);
    }

    private boolean pidExists(String pid) {
        for (ProcessInput p : processes) {
            if (p.getPid().equalsIgnoreCase(pid)) {
                return true;
            }
        }
        return false;
    }

    private void triggerSingleRun() {
        try {
            ProcessValidator.validateProcessList(processes);
            AlgorithmType type = (AlgorithmType) algorithmCombo.getSelectedItem();
            int quantum = type == AlgorithmType.ROUND_ROBIN
                    ? ProcessValidator.validateTimeQuantum(quantumField.getText())
                    : 1;
            clearErrorStatus();
            listener.onRunSingle(type, getProcesses(), quantum);
        } catch (ValidationException ex) {
            showValidationError(ex.getMessage());
        }
    }

    private void triggerCompareRun() {
        try {
            ProcessValidator.validateProcessList(processes);
            int quantum = ProcessValidator.validateTimeQuantum(quantumField.getText());
            clearErrorStatus();
            listener.onCompareAll(getProcesses(), quantum);
        } catch (ValidationException ex) {
            showValidationError(ex.getMessage());
        }
    }

    private void updateActionStates() {
        boolean hasSelection = selectedRowIndex >= 0 && selectedRowIndex < processes.size();
        updateButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
        styleButton(
                updateButton,
                hasSelection ? Theme.ACCENT_TEAL : Theme.BG_TABLE_HEADER,
                hasSelection ? Color.WHITE : Theme.TEXT_SECONDARY);
        styleButton(
                deleteButton,
                hasSelection ? Theme.ACCENT_RED : Theme.BG_TABLE_HEADER,
                hasSelection ? Color.WHITE : Theme.TEXT_SECONDARY);
        updateQuantumState();
    }

    private void updateQuantumState() {
        AlgorithmType selected = (AlgorithmType) algorithmCombo.getSelectedItem();
        boolean isRr = selected == AlgorithmType.ROUND_ROBIN;
        quantumField.setBackground(isRr ? new Color(239, 246, 255) : Color.WHITE);
    }

    private void showValidationError(String message) {
        statusLabel.setForeground(Theme.ACCENT_RED);
        statusLabel.setText(message);
        statusLabel.setToolTipText(message);
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    private void clearErrorStatus() {
        statusLabel.setText(" ");
        statusLabel.setToolTipText(null);
    }

    public void setProcesses(List<ProcessInput> newProcesses) {
        processes.clear();
        for (int i = 0; i < newProcesses.size(); i++) {
            processes.add(newProcesses.get(i).withInputOrder(i));
        }
        tableModel.fireTableDataChanged();
        clearFormSelection();
        clearErrorStatus();
    }

    public List<ProcessInput> getProcesses() {
        return Collections.unmodifiableList(new ArrayList<>(processes));
    }

    public AlgorithmType getSelectedAlgorithm() {
        return (AlgorithmType) algorithmCombo.getSelectedItem();
    }

    public int getTimeQuantumOrDefault() {
        try {
            return ProcessValidator.validateTimeQuantum(quantumField.getText());
        } catch (ValidationException ex) {
            return 2;
        }
    }

    private static void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker(), 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    private final class ProcessTableModel extends AbstractTableModel {
        private final String[] columns = {"PID", "Arrival (AT)", "Burst (BT)", "Priority"};

        @Override
        public int getRowCount() {
            return processes.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            ProcessInput p = processes.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> p.getPid();
                case 1 -> p.getArrivalTime();
                case 2 -> p.getBurstTime();
                case 3 -> p.getPriority();
                default -> "";
            };
        }
    }

    private static final class PidBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(CENTER);
            setFont(Theme.FONT_BODY_BOLD);
            if (!isSelected && value != null) {
                Color pidColor = Theme.colorForPid(value.toString());
                setForeground(pidColor.darker());
            }
            return this;
        }
    }
}
