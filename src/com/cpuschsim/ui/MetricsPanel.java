package com.cpuschsim.ui;

import com.cpuschsim.model.ProcessResult;
import com.cpuschsim.model.SimulationResult;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Displays KPI summary cards (Avg WT, Avg TAT, Avg RT, CPU Utilization, Throughput)
 * and the per-process CT, TAT, WT, and RT breakdown table.
 */
public class MetricsPanel extends JPanel {

    private final JLabel avgWtValue = createKpiValueLabel(Theme.ACCENT_BLUE);
    private final JLabel avgTatValue = createKpiValueLabel(Theme.ACCENT_TEAL);
    private final JLabel avgRtValue = createKpiValueLabel(Theme.ACCENT_AMBER);
    private final JLabel cpuUtilValue = createKpiValueLabel(Theme.ACCENT_EMERALD);
    private final JLabel throughputValue = createKpiValueLabel(Theme.TEXT_PRIMARY);
    private final JLabel spanSubLabel = new JLabel("Total Time: - | Idle Time: -");

    private final MetricsTableModel tableModel = new MetricsTableModel();
    private final JTable metricsTable = new JTable(tableModel);
    private String highlightedPid = null;

    public MetricsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_APP);

        add(buildKpiRow(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);
    }

    private JPanel buildKpiRow() {
        JPanel row = new JPanel(new GridLayout(1, 5, 10, 0));
        row.setOpaque(false);

        row.add(createKpiCard("Avg Waiting Time", avgWtValue, "WT = TAT - BT"));
        row.add(createKpiCard("Avg Turnaround Time", avgTatValue, "TAT = CT - AT"));
        row.add(createKpiCard("Avg Response Time", avgRtValue, "RT = Start - AT"));
        row.add(createKpiCard("CPU Utilization", cpuUtilValue, "Busy / Total Time"));
        row.add(createKpiCard("Throughput", throughputValue, spanSubLabel));

        return row;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, String subtitle) {
        JLabel sub = new JLabel(subtitle);
        sub.setFont(Theme.FONT_SUBTITLE);
        sub.setForeground(Theme.TEXT_SECONDARY);
        return createKpiCard(title, valueLabel, sub);
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, JLabel subtitleLabel) {
        JPanel card = Theme.createCardPanel();
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.FONT_SUBTITLE);
        titleLbl.setForeground(Theme.TEXT_SECONDARY);

        subtitleLabel.setFont(Theme.FONT_SUBTITLE);
        subtitleLabel.setForeground(Theme.TEXT_SECONDARY);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subtitleLabel, BorderLayout.SOUTH);
        return card;
    }

    private static JLabel createKpiValueLabel(Color color) {
        JLabel lbl = new JLabel("-");
        lbl.setFont(Theme.FONT_KPI_VALUE);
        lbl.setForeground(color);
        return lbl;
    }

    private JPanel buildTableCard() {
        JPanel card = Theme.createCardPanel();

        JLabel title = new JLabel("Process Metrics Table (CT, TAT, WT, RT)");
        title.setFont(Theme.FONT_CARD_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        metricsTable.setRowHeight(26);
        metricsTable.setFont(Theme.FONT_BODY);
        metricsTable.getTableHeader().setFont(Theme.FONT_BODY_BOLD);
        metricsTable.getTableHeader().setBackground(Theme.BG_TABLE_HEADER);
        metricsTable.setFillsViewportHeight(true);

        HighlightCellRenderer renderer = new HighlightCellRenderer();
        for (int i = 0; i < metricsTable.getColumnCount(); i++) {
            metricsTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        JScrollPane scroll = new JScrollPane(metricsTable);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
        card.add(scroll, BorderLayout.CENTER);

        JLabel footer = new JLabel(
                "Formulas: CT = Completion Time | TAT = CT - AT | WT = TAT - BT | RT = First Start - AT");
        footer.setFont(Theme.FONT_SUBTITLE);
        footer.setForeground(Theme.TEXT_SECONDARY);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    /**
     * Populates KPI cards and table rows from a completed SimulationResult.
     */
    public void setSimulationResult(SimulationResult result) {
        avgWtValue.setText(String.format("%.2f", result.getAverageWaitingTime()));
        avgTatValue.setText(String.format("%.2f", result.getAverageTurnaroundTime()));
        avgRtValue.setText(String.format("%.2f", result.getAverageResponseTime()));
        cpuUtilValue.setText(String.format("%.1f%%", result.getCpuUtilization()));
        throughputValue.setText(String.format("%.3f /u", result.getThroughput()));
        spanSubLabel.setText(String.format(
                "Total: %du | Idle: %du", result.getTotalTime(), result.getTotalIdleTime()));

        highlightedPid = null;
        tableModel.setResults(result.getProcessResults());
    }

    /**
     * Clears displayed metrics when the process queue is emptied.
     */
    public void clearResults() {
        avgWtValue.setText("-");
        avgTatValue.setText("-");
        avgRtValue.setText("-");
        cpuUtilValue.setText("-");
        throughputValue.setText("-");
        spanSubLabel.setText("Total Time: - | Idle Time: -");
        highlightedPid = null;
        tableModel.setResults(List.of());
    }

    /**
     * Highlights the row matching the selected PID from the Gantt chart.
     */
    public void highlightPid(String pid) {
        this.highlightedPid = pid;
        metricsTable.repaint();
    }

    private final class MetricsTableModel extends AbstractTableModel {
        private final String[] columns = {
                "PID", "AT", "BT", "Priority", "First Start", "CT", "TAT", "WT", "RT"
        };
        private List<ProcessResult> rows = new ArrayList<>();

        void setResults(List<ProcessResult> results) {
            this.rows = new ArrayList<>(results);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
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
            ProcessResult r = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> r.getPid();
                case 1 -> r.getArrivalTime();
                case 2 -> r.getBurstTime();
                case 3 -> r.getPriority();
                case 4 -> r.getFirstStartTime();
                case 5 -> r.getCompletionTime();
                case 6 -> r.getTurnaroundTime();
                case 7 -> r.getWaitingTime();
                case 8 -> r.getResponseTime();
                default -> "";
            };
        }
    }

    private final class HighlightCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(CENTER);
            String rowPid = String.valueOf(table.getValueAt(row, 0));
            boolean isPidHighlighted = highlightedPid != null && highlightedPid.equals(rowPid);

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else if (isPidHighlighted) {
                setBackground(Theme.HIGHLIGHT_ROW_BG);
                setForeground(Theme.TEXT_PRIMARY);
            } else {
                setBackground(row % 2 == 0 ? Color.WHITE : Theme.BG_SUBTLE);
                setForeground(Theme.TEXT_PRIMARY);
            }

            if (column == 0 && !isSelected) {
                setFont(Theme.FONT_BODY_BOLD);
                setForeground(Theme.colorForPid(rowPid).darker());
            } else {
                setFont(column >= 5 ? Theme.FONT_BODY_BOLD : Theme.FONT_BODY);
            }
            return this;
        }
    }
}

