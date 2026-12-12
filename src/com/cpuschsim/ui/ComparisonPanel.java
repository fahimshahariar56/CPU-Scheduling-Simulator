package com.cpuschsim.ui;

import com.cpuschsim.model.SimulationResult;
import com.cpuschsim.service.ComparisonReport;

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
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

/**
 * Displays the 4-algorithm comparison summary table, best-algorithm callout banner,
 * and AWT bar/Gantt comparison charts.
 */
public class ComparisonPanel extends JPanel {

    private final JLabel winnerLabel = new JLabel("Run 'Compare All 4' to evaluate all algorithms.");
    private final ComparisonTableModel tableModel = new ComparisonTableModel();
    private final JTable comparisonTable = new JTable(tableModel);
    private final ComparisonChartPanel chartPanel = new ComparisonChartPanel();

    private double bestAvgWt = Double.MAX_VALUE;
    private double bestAvgTat = Double.MAX_VALUE;

    public ComparisonPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_APP);

        add(buildSummaryCard(), BorderLayout.NORTH);
        add(buildChartsCard(), BorderLayout.CENTER);
    }

    private JPanel buildSummaryCard() {
        JPanel card = Theme.createCardPanel();

        JPanel header = new JPanel(new BorderLayout(8, 4));
        header.setOpaque(false);

        JLabel title = new JLabel("Algorithm Comparison Summary");
        title.setFont(Theme.FONT_CARD_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        winnerLabel.setFont(Theme.FONT_BODY_BOLD);
        winnerLabel.setForeground(Theme.ACCENT_EMERALD);
        header.add(winnerLabel, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);

        comparisonTable.setRowHeight(26);
        comparisonTable.setFont(Theme.FONT_BODY);
        comparisonTable.getTableHeader().setFont(Theme.FONT_BODY_BOLD);
        comparisonTable.getTableHeader().setBackground(Theme.BG_TABLE_HEADER);
        comparisonTable.setFillsViewportHeight(true);

        BestCellRenderer renderer = new BestCellRenderer();
        int[] columnWidths = {235, 72, 75, 72, 92, 85, 78, 72};
        for (int i = 0; i < comparisonTable.getColumnCount(); i++) {
            comparisonTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
            comparisonTable.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
        }

        JScrollPane scroll = new JScrollPane(comparisonTable);
        scroll.setPreferredSize(new Dimension(760, 132));
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildChartsCard() {
        JPanel card = Theme.createCardPanel();
        JScrollPane scroll = new JScrollPane(chartPanel);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
        scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    /**
     * Populates the table, winner callout, and AWT charts with a fresh ComparisonReport.
     */
    public void setComparisonReport(ComparisonReport report) {
        SimulationResult bestWt = report.getBestByWaitingTime();
        SimulationResult bestTat = report.getBestByTurnaroundTime();
        bestAvgWt = bestWt.getAverageWaitingTime();
        bestAvgTat = bestTat.getAverageTurnaroundTime();

        winnerLabel.setText(String.format(
                "Best Avg WT: %s (%.2f)  |  Best Avg TAT: %s (%.2f)",
                report.getShortName(bestWt), bestAvgWt,
                report.getShortName(bestTat), bestAvgTat));

        tableModel.setResults(report.getResults());
        chartPanel.setComparisonReport(report);
    }

    /**
     * Clears comparison results when the process queue is emptied.
     */
    public void clearResults() {
        bestAvgWt = Double.MAX_VALUE;
        bestAvgTat = Double.MAX_VALUE;
        winnerLabel.setText("Run 'Compare All 4' to evaluate all algorithms.");
        tableModel.setResults(List.of());
        chartPanel.setComparisonReport(null);
    }

    private final class ComparisonTableModel extends AbstractTableModel {
        private final String[] columns = {
                "Algorithm", "Avg WT", "Avg TAT", "Avg RT", "CPU Util (%)", "Throughput", "Total Time", "Idle Time"
        };
        private List<SimulationResult> rows = new ArrayList<>();

        void setResults(List<SimulationResult> results) {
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
            SimulationResult r = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> r.getAlgorithmName();
                case 1 -> String.format("%.2f", r.getAverageWaitingTime());
                case 2 -> String.format("%.2f", r.getAverageTurnaroundTime());
                case 3 -> String.format("%.2f", r.getAverageResponseTime());
                case 4 -> String.format("%.1f%%", r.getCpuUtilization());
                case 5 -> String.format("%.3f", r.getThroughput());
                case 6 -> r.getTotalTime();
                case 7 -> r.getTotalIdleTime();
                default -> "";
            };
        }

        SimulationResult getRow(int row) {
            return rows.get(row);
        }
    }

    private final class BestCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(column == 0 ? LEFT : CENTER);
            setFont(column == 0 ? Theme.FONT_BODY_BOLD : Theme.FONT_BODY);

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
                return this;
            }

            SimulationResult result = tableModel.getRow(row);
            boolean isBestWt = column == 1 && Math.abs(result.getAverageWaitingTime() - bestAvgWt) < 1e-6;
            boolean isBestTat = column == 2 && Math.abs(result.getAverageTurnaroundTime() - bestAvgTat) < 1e-6;

            if (isBestWt || isBestTat) {
                setBackground(Theme.HIGHLIGHT_BEST_BG);
                setForeground(Theme.ACCENT_EMERALD.darker());
                setFont(Theme.FONT_BODY_BOLD);
            } else {
                setBackground(row % 2 == 0 ? Color.WHITE : Theme.BG_SUBTLE);
                setForeground(Theme.TEXT_PRIMARY);
            }
            return this;
        }
    }
}

