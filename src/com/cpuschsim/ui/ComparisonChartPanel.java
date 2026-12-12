package com.cpuschsim.ui;

import com.cpuschsim.model.GanttSlice;
import com.cpuschsim.model.SimulationResult;
import com.cpuschsim.service.ComparisonReport;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Java AWT visualization comparing all four scheduling algorithms via:
 * <ol>
 *   <li>A grouped bar chart of Average Waiting Time, Turnaround Time, and Response Time</li>
 *   <li>A unified-axis stacked Gantt timeline across FCFS, SJF, Priority, and Round Robin</li>
 * </ol>
 */
public class ComparisonChartPanel extends JPanel {

    private static final Color COLOR_WT = Theme.ACCENT_BLUE;
    private static final Color COLOR_TAT = Theme.ACCENT_TEAL;
    private static final Color COLOR_RT = Theme.ACCENT_AMBER;

    private ComparisonReport report;
    private final List<BarHitBox> barHitBoxes = new ArrayList<>();
    private BarHitBox hoveredBar = null;

    public ComparisonChartPanel() {
        setBackground(Color.WHITE);
        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                updateHover(e.getPoint());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveredBar != null) {
                    hoveredBar = null;
                    setToolTipText(null);
                    repaint();
                }
            }
        };
        addMouseMotionListener(mouseAdapter);
        addMouseListener(mouseAdapter);
    }

    public void setComparisonReport(ComparisonReport report) {
        this.report = report;
        this.hoveredBar = null;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(740, 415);
    }

    private void updateHover(Point p) {
        BarHitBox found = null;
        for (BarHitBox box : barHitBoxes) {
            if (box.rect.contains(p)) {
                found = box;
                break;
            }
        }
        if (found != hoveredBar) {
            hoveredBar = found;
            if (found != null) {
                setToolTipText(String.format("%s - %s: %.2f", found.algName, found.metricName, found.value));
            } else {
                setToolTipText(null);
            }
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        barHitBoxes.clear();

        if (report == null || report.getResults().isEmpty()) {
            g2.setFont(Theme.FONT_BODY);
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.drawString("Click 'Compare All 4' to generate algorithm comparison charts.", 28, 60);
            g2.dispose();
            return;
        }

        int width = Math.max(getWidth(), 680);
        int barChartTop = 34;
        int barChartHeight = 158;
        drawGroupedBarChart(g2, 56, barChartTop, width - 90, barChartHeight);

        int ganttTop = barChartTop + barChartHeight + 52;
        drawStackedGanttComparison(g2, 56, ganttTop, width - 34);

        g2.dispose();
    }

    private void drawGroupedBarChart(Graphics2D g2, int left, int top, int chartWidth, int chartHeight) {
        List<SimulationResult> results = report.getResults();

        // Section title & Legend
        g2.setFont(Theme.FONT_CARD_TITLE);
        g2.setColor(Theme.TEXT_PRIMARY);
        String chartTitle = "Average Time Metrics Comparison (Lower is Better)";
        g2.drawString(chartTitle, left, top - 16);
        int titleRight = left + g2.getFontMetrics().stringWidth(chartTitle);

        int legendX = Math.max(titleRight + 20, left + chartWidth - 235);
        drawBarLegend(g2, legendX, top - 26);

        double maxMetric = 1.0;
        for (SimulationResult r : results) {
            maxMetric = Math.max(maxMetric, r.getAverageTurnaroundTime());
            maxMetric = Math.max(maxMetric, r.getAverageWaitingTime());
            maxMetric = Math.max(maxMetric, r.getAverageResponseTime());
        }
        double yScaleMax = niceCeiling(maxMetric);

        // Gridlines (5 horizontal bands)
        int gridLines = 5;
        g2.setFont(Theme.FONT_MONO);
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= gridLines; i++) {
            double ratio = i / (double) gridLines;
            int y = top + chartHeight - (int) Math.round(ratio * chartHeight);
            g2.setColor(i == 0 ? Theme.BORDER_STRONG : new Color(235, 240, 247));
            g2.drawLine(left, y, left + chartWidth, y);

            String axisLbl = String.format("%.1f", ratio * yScaleMax);
            int lw = fm.stringWidth(axisLbl);
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.drawString(axisLbl, left - lw - 8, y + 4);
        }

        // Draw algorithm groups
        int groupCount = results.size();
        int groupWidth = chartWidth / groupCount;
        int barWidth = Math.max(16, Math.min(34, (groupWidth - 40) / 3));
        int barGap = 6;
        int clusterWidth = barWidth * 3 + barGap * 2;

        for (int i = 0; i < groupCount; i++) {
            SimulationResult r = results.get(i);
            String shortName = report.getShortName(r);
            int groupX = left + i * groupWidth + (groupWidth - clusterWidth) / 2;

            drawSingleBar(g2, shortName, "Avg WT", r.getAverageWaitingTime(),
                    COLOR_WT, groupX, top, chartHeight, barWidth, yScaleMax);
            drawSingleBar(g2, shortName, "Avg TAT", r.getAverageTurnaroundTime(),
                    COLOR_TAT, groupX + barWidth + barGap, top, chartHeight, barWidth, yScaleMax);
            drawSingleBar(g2, shortName, "Avg RT", r.getAverageResponseTime(),
                    COLOR_RT, groupX + (barWidth + barGap) * 2, top, chartHeight, barWidth, yScaleMax);

            // X-axis algorithm label
            g2.setFont(Theme.FONT_BODY_BOLD);
            FontMetrics algFm = g2.getFontMetrics();
            int nw = algFm.stringWidth(shortName);
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.drawString(shortName, groupX + (clusterWidth - nw) / 2, top + chartHeight + 20);
        }
    }

    private void drawSingleBar(
            Graphics2D g2,
            String algName,
            String metricName,
            double value,
            Color color,
            int x,
            int top,
            int chartHeight,
            int width,
            double yScaleMax) {
        int barHeight = (int) Math.round((value / yScaleMax) * chartHeight);
        if (value > 0 && barHeight < 3) {
            barHeight = 3;
        }
        int y = top + chartHeight - barHeight;
        Rectangle rect = new Rectangle(x, y, width, barHeight);
        BarHitBox hitBox = new BarHitBox(rect, algName, metricName, value);
        barHitBoxes.add(hitBox);

        boolean isHovered = hoveredBar != null
                && hoveredBar.algName.equals(algName)
                && hoveredBar.metricName.equals(metricName);

        g2.setColor(isHovered ? color.darker() : color);
        g2.fillRoundRect(x, y, width, Math.max(barHeight, 1), 5, 5);
        if (isHovered) {
            g2.setColor(Theme.BG_HEADER);
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawRoundRect(x, y, width, Math.max(barHeight, 1), 5, 5);
            g2.setStroke(new BasicStroke(1.0f));
        }

        // Value label above bar
        g2.setFont(Theme.FONT_SUBTITLE);
        FontMetrics fm = g2.getFontMetrics();
        String valStr = String.format("%.1f", value);
        int vw = fm.stringWidth(valStr);
        g2.setColor(Theme.TEXT_PRIMARY);
        g2.drawString(valStr, x + (width - vw) / 2, Math.max(top + 10, y - 4));
    }

    private void drawBarLegend(Graphics2D g2, int x, int y) {
        String[] labels = {"Avg WT", "Avg TAT", "Avg RT"};
        Color[] colors = {COLOR_WT, COLOR_TAT, COLOR_RT};
        g2.setFont(Theme.FONT_SUBTITLE);
        int cursor = x;
        for (int i = 0; i < labels.length; i++) {
            g2.setColor(colors[i]);
            g2.fillRoundRect(cursor, y, 12, 12, 3, 3);
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.drawString(labels[i], cursor + 16, y + 10);
            cursor += 16 + g2.getFontMetrics().stringWidth(labels[i]) + 16;
        }
    }

    private void drawStackedGanttComparison(Graphics2D g2, int labelLeft, int top, int rightEdge) {
        List<SimulationResult> results = report.getResults();
        g2.setFont(Theme.FONT_CARD_TITLE);
        g2.setColor(Theme.TEXT_PRIMARY);
        g2.drawString("Unified Timeline Gantt Comparison", labelLeft, top - 16);

        g2.setFont(Theme.FONT_BODY_BOLD);
        FontMetrics labelFm = g2.getFontMetrics();
        int maxLabelWidth = 0;
        for (SimulationResult r : results) {
            maxLabelWidth = Math.max(maxLabelWidth, labelFm.stringWidth(report.getShortName(r)));
        }
        int left = labelLeft + maxLabelWidth + 14;
        int timelineWidth = Math.max(240, rightEdge - left);

        int maxTime = 1;
        for (SimulationResult r : results) {
            maxTime = Math.max(maxTime, r.getTotalTime());
        }
        double scale = timelineWidth / (double) maxTime;
        int rowHeight = 25;
        int rowGap = 8;

        for (int row = 0; row < results.size(); row++) {
            SimulationResult r = results.get(row);
            int y = top + row * (rowHeight + rowGap);

            g2.setFont(Theme.FONT_BODY_BOLD);
            g2.setColor(Theme.TEXT_PRIMARY);
            g2.drawString(report.getShortName(r), labelLeft, y + 19);

            // Track background
            g2.setColor(Theme.BG_SUBTLE);
            g2.fillRoundRect(left, y, timelineWidth, rowHeight, 5, 5);

            for (GanttSlice slice : r.getGanttSlices()) {
                int sx = left + (int) Math.round(slice.getStartTime() * scale);
                int ex = left + (int) Math.round(slice.getEndTime() * scale);
                int sw = Math.max(2, ex - sx);

                RoundRectangle2D box = new RoundRectangle2D.Double(sx, y, sw, rowHeight, 4, 4);
                if (slice.isIdle()) {
                    g2.setColor(Theme.BG_IDLE);
                } else {
                    g2.setColor(Theme.colorForPid(slice.getPid()));
                }
                g2.fill(box);
                g2.setColor(Color.WHITE);
                g2.draw(box);

                if (!slice.isIdle() && sw >= 22) {
                    g2.setFont(Theme.FONT_SUBTITLE);
                    FontMetrics fm = g2.getFontMetrics();
                    int tw = fm.stringWidth(slice.getPid());
                    if (sw >= tw + 4) {
                        g2.setColor(Theme.contrastTextFor(Theme.colorForPid(slice.getPid())));
                        g2.drawString(slice.getPid(), sx + (sw - tw) / 2, y + 17);
                    }
                }
            }
        }

        // Unified bottom time axis
        int axisY = top + results.size() * (rowHeight + rowGap) - 2;
        g2.setColor(Theme.BORDER_STRONG);
        g2.drawLine(left, axisY, left + timelineWidth, axisY);

        g2.setFont(Theme.FONT_MONO);
        FontMetrics fm = g2.getFontMetrics();
        int tickStep = Math.max(1, (int) Math.ceil(maxTime / 10.0));
        int lastLabelRight = Integer.MIN_VALUE;
        for (int t = 0; t <= maxTime; t += tickStep) {
            int tx = left + (int) Math.round(t * scale);
            g2.setColor(Theme.BORDER_STRONG);
            g2.drawLine(tx, axisY, tx, axisY + 5);
            String label = String.valueOf(t);
            int lw = fm.stringWidth(label);
            int lx = tx - lw / 2;
            if (lx > lastLabelRight + 6) {
                g2.setColor(Theme.TEXT_SECONDARY);
                g2.drawString(label, lx, axisY + 17);
                lastLabelRight = lx + lw;
            }
        }
        if (maxTime % tickStep != 0) {
            int tx = left + timelineWidth;
            g2.setColor(Theme.BORDER_STRONG);
            g2.drawLine(tx, axisY, tx, axisY + 5);
            String label = String.valueOf(maxTime);
            int lw = fm.stringWidth(label);
            int lx = tx - lw / 2;
            if (lx > lastLabelRight + 6) {
                g2.setColor(Theme.TEXT_SECONDARY);
                g2.drawString(label, lx, axisY + 17);
            }
        }
    }

    private static double niceCeiling(double value) {
        if (value <= 5.0) {
            return Math.ceil(value);
        }
        double magnitude = Math.pow(10, Math.floor(Math.log10(value)));
        double normalized = value / magnitude;
        double nice;
        if (normalized <= 1.2) {
            nice = 1.2;
        } else if (normalized <= 1.5) {
            nice = 1.5;
        } else if (normalized <= 2.0) {
            nice = 2.0;
        } else if (normalized <= 3.0) {
            nice = 3.0;
        } else if (normalized <= 5.0) {
            nice = 5.0;
        } else if (normalized <= 8.0) {
            nice = 8.0;
        } else {
            nice = 10.0;
        }
        return nice * magnitude;
    }

    private record BarHitBox(Rectangle rect, String algName, String metricName, double value) {
    }
}

