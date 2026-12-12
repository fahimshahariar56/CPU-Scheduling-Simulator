package com.cpuschsim.ui;

import com.cpuschsim.model.GanttSlice;
import com.cpuschsim.model.SimulationResult;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Interactive Java AWT/Swing Gantt Chart panel supporting:
 * <ul>
 *   <li>Hover inspection of exact slice intervals and remaining burst</li>
 *   <li>Click-to-select process highlighting synchronized with metrics table</li>
 *   <li>Diagonal-hatched CPU IDLE blocks</li>
 *   <li>Zoom scaling and step-by-step / animated timeline playback</li>
 * </ul>
 */
public class GanttChartPanel extends JPanel {

    private final GanttCanvas canvas = new GanttCanvas();
    private final JScrollPane scrollPane = new JScrollPane(canvas);
    private final JLabel titleLabel = new JLabel("Interactive Gantt Chart");
    private final JLabel inspectorLabel = new JLabel("Hover slice for details | Click to highlight.");

    private final JButton playButton = new JButton("Play");
    private final JButton stepButton = new JButton("Step");
    private final JButton resetButton = new JButton("Reset");
    private final JSlider timeSlider = new JSlider(0, 1, 1);
    private final JSlider zoomSlider = new JSlider(18, 60, 32);

    private final Timer playbackTimer;
    private Consumer<String> onProcessSelected;
    private SimulationResult currentResult;
    private int visibleTime = 0;
    private boolean updatingSlider = false;

    public GanttChartPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(Theme.BG_CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_LIGHT, 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        add(buildHeader(), BorderLayout.NORTH);

        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setPreferredSize(new Dimension(780, 215));
        add(scrollPane, BorderLayout.CENTER);

        add(buildFooter(), BorderLayout.SOUTH);

        playbackTimer = new Timer(220, e -> advanceOneTick());
        wireControls();
    }

    private JPanel buildHeader() {
        JPanel top = new JPanel(new BorderLayout(8, 4));
        top.setOpaque(false);

        titleLabel.setFont(Theme.FONT_CARD_TITLE);
        titleLabel.setForeground(Theme.TEXT_PRIMARY);
        top.add(titleLabel, BorderLayout.WEST);

        inspectorLabel.setFont(Theme.FONT_SUBTITLE);
        inspectorLabel.setForeground(Theme.ACCENT_BLUE);
        top.add(inspectorLabel, BorderLayout.EAST);

        return top;
    }

    private JPanel buildFooter() {
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        controls.setOpaque(false);

        playButton.setFont(Theme.FONT_SUBTITLE);
        stepButton.setFont(Theme.FONT_SUBTITLE);
        resetButton.setFont(Theme.FONT_SUBTITLE);

        JLabel scrubLbl = new JLabel("Timeline:");
        scrubLbl.setFont(Theme.FONT_SUBTITLE);
        timeSlider.setPreferredSize(new Dimension(170, 22));
        timeSlider.setOpaque(false);

        JLabel zoomLbl = new JLabel("Zoom:");
        zoomLbl.setFont(Theme.FONT_SUBTITLE);
        zoomSlider.setPreferredSize(new Dimension(100, 22));
        zoomSlider.setOpaque(false);

        controls.add(playButton);
        controls.add(stepButton);
        controls.add(resetButton);
        controls.add(scrubLbl);
        controls.add(timeSlider);
        controls.add(zoomLbl);
        controls.add(zoomSlider);

        return controls;
    }

    private void wireControls() {
        playButton.addActionListener(e -> togglePlayback());
        stepButton.addActionListener(e -> stepToNextSlice());
        resetButton.addActionListener(e -> resetPlayback());

        timeSlider.addChangeListener(e -> {
            if (!updatingSlider && currentResult != null) {
                visibleTime = timeSlider.getValue();
                canvas.repaint();
            }
        });

        zoomSlider.addChangeListener(e -> {
            canvas.setPixelsPerTick(zoomSlider.getValue());
            canvas.revalidate();
            canvas.repaint();
        });
    }

    public void setOnProcessSelected(Consumer<String> onProcessSelected) {
        this.onProcessSelected = onProcessSelected;
    }

    /**
     * Loads a new SimulationResult and immediately displays the full Gantt timeline.
     */
    public void setSimulationResult(SimulationResult result) {
        playbackTimer.stop();
        playButton.setText("Play");
        this.currentResult = result;
        titleLabel.setText("Interactive Gantt Chart - " + result.getAlgorithmName());
        inspectorLabel.setText("Hover slice for details | Click to highlight.");

        int total = Math.max(1, result.getTotalTime());
        visibleTime = result.getTotalTime();
        updatingSlider = true;
        try {
            timeSlider.setMinimum(0);
            timeSlider.setMaximum(total);
            timeSlider.setValue(visibleTime);
        } finally {
            updatingSlider = false;
        }

        canvas.setResult(result);
        scrollPane.getHorizontalScrollBar().setValue(0);
        canvas.revalidate();
        scrollPane.revalidate();
        revalidate();
        canvas.repaint();
        repaint();
    }

    /**
     * Clears the Gantt chart when the process queue is emptied.
     */
    public void clearResults() {
        playbackTimer.stop();
        playButton.setText("Play");
        this.currentResult = null;
        this.visibleTime = 0;
        titleLabel.setText("Interactive Gantt Chart");
        inspectorLabel.setText("Add processes and click Run Simulation to view the Gantt chart.");
        updatingSlider = true;
        try {
            timeSlider.setMinimum(0);
            timeSlider.setMaximum(1);
            timeSlider.setValue(0);
        } finally {
            updatingSlider = false;
        }
        canvas.setResult(null);
        canvas.revalidate();
        canvas.repaint();
    }

    public void setHighlightedPid(String pid) {
        canvas.setSelectedPid(pid);
    }

    private void togglePlayback() {
        if (currentResult == null) {
            return;
        }
        if (playbackTimer.isRunning()) {
            playbackTimer.stop();
            playButton.setText("Play");
        } else {
            if (visibleTime >= currentResult.getTotalTime()) {
                visibleTime = 0;
                setSliderValueSafely(0);
            }
            playbackTimer.start();
            playButton.setText("Pause");
        }
    }

    private void advanceOneTick() {
        if (currentResult == null) {
            playbackTimer.stop();
            return;
        }
        if (visibleTime < currentResult.getTotalTime()) {
            visibleTime++;
            setSliderValueSafely(visibleTime);
            canvas.repaint();
        } else {
            playbackTimer.stop();
            playButton.setText("Play");
        }
    }

    private void stepToNextSlice() {
        if (currentResult == null) {
            return;
        }
        playbackTimer.stop();
        playButton.setText("Play");
        for (GanttSlice slice : currentResult.getGanttSlices()) {
            if (slice.getEndTime() > visibleTime) {
                visibleTime = slice.getEndTime();
                setSliderValueSafely(visibleTime);
                canvas.repaint();
                return;
            }
        }
    }

    private void resetPlayback() {
        if (currentResult == null) {
            return;
        }
        playbackTimer.stop();
        playButton.setText("Play");
        visibleTime = 0;
        setSliderValueSafely(0);
        canvas.repaint();
    }

    private void setSliderValueSafely(int value) {
        updatingSlider = true;
        try {
            timeSlider.setValue(value);
        } finally {
            updatingSlider = false;
        }
    }

    /**
     * Custom Java AWT Graphics2D surface rendering the interactive Gantt timeline.
     */
    private final class GanttCanvas extends JPanel {

        private static final int LEFT_PAD = 28;
        private static final int RIGHT_PAD = 28;
        private static final int BAR_TOP = 38;
        private static final int BAR_HEIGHT = 64;
        private static final int MAX_CANVAS_WIDTH = 4200;

        private int pixelsPerTick = 32;
        private SimulationResult result;
        private int hoveredIndex = -1;
        private String selectedPid = null;
        private final List<Rectangle> sliceBounds = new ArrayList<>();

        GanttCanvas() {
            setBackground(Color.WHITE);
            MouseAdapter mouseHandler = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    updateHover(e.getPoint());
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (hoveredIndex != -1) {
                        hoveredIndex = -1;
                        inspectorLabel.setText("Hover slice for details | Click to highlight.");
                        repaint();
                    }
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    handleClick(e.getPoint());
                }
            };
            addMouseMotionListener(mouseHandler);
            addMouseListener(mouseHandler);
        }

        void setPixelsPerTick(int px) {
            this.pixelsPerTick = px;
        }

        void setResult(SimulationResult result) {
            this.result = result;
            this.hoveredIndex = -1;
            this.selectedPid = null;
        }

        void setSelectedPid(String pid) {
            this.selectedPid = pid;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            int totalTicks = result == null ? 20 : Math.max(10, result.getTotalTime());
            long rawWidth = (long) LEFT_PAD + RIGHT_PAD + (long) totalTicks * pixelsPerTick;
            int width = (int) Math.min(MAX_CANVAS_WIDTH, Math.max(720L, rawWidth));
            return new Dimension(width, 185);
        }

        private void updateHover(Point point) {
            if (result == null) {
                return;
            }
            int newHover = -1;
            for (int i = 0; i < sliceBounds.size(); i++) {
                if (sliceBounds.get(i).contains(point)) {
                    newHover = i;
                    break;
                }
            }
            if (newHover != hoveredIndex) {
                hoveredIndex = newHover;
                if (hoveredIndex >= 0) {
                    GanttSlice s = result.getGanttSlices().get(hoveredIndex);
                    if (s.isIdle()) {
                        inspectorLabel.setText(String.format(
                                "CPU IDLE | %d -> %d (Duration: %d)",
                                s.getStartTime(), s.getEndTime(), s.getDuration()));
                    } else {
                        inspectorLabel.setText(String.format(
                                "%s | %d -> %d (Duration: %d, Remaining: %d)",
                                s.getPid(), s.getStartTime(), s.getEndTime(),
                                s.getDuration(), s.getRemainingAfter()));
                    }
                } else {
                    inspectorLabel.setText("Hover slice for details | Click to highlight.");
                }
                repaint();
            }
        }

        private void handleClick(Point point) {
            if (result == null) {
                return;
            }
            String clickedPid = null;
            for (int i = 0; i < sliceBounds.size(); i++) {
                if (sliceBounds.get(i).contains(point)) {
                    GanttSlice s = result.getGanttSlices().get(i);
                    if (!s.isIdle()) {
                        clickedPid = s.getPid();
                    }
                    break;
                }
            }
            if (clickedPid != null && clickedPid.equals(selectedPid)) {
                selectedPid = null;
            } else {
                selectedPid = clickedPid;
            }
            if (onProcessSelected != null) {
                onProcessSelected.accept(selectedPid);
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            sliceBounds.clear();

            if (result == null || result.getGanttSlices().isEmpty()) {
                g2.setFont(Theme.FONT_BODY);
                g2.setColor(Theme.TEXT_SECONDARY);
                g2.drawString("Run a simulation to view the Gantt chart.", LEFT_PAD, 80);
                g2.dispose();
                return;
            }

            List<GanttSlice> slices = result.getGanttSlices();
            int totalTime = Math.max(1, result.getTotalTime());
            int targetWidth = Math.max(getWidth(), getPreferredSize().width);
            int usableWidth = Math.max(200, targetWidth - LEFT_PAD - RIGHT_PAD);
            double tickScale = usableWidth / (double) totalTime;

            // Draw subtle timeline track background
            g2.setColor(Theme.BG_SUBTLE);
            g2.fillRoundRect(LEFT_PAD, BAR_TOP, usableWidth, BAR_HEIGHT, 8, 8);
            g2.setColor(Theme.BORDER_LIGHT);
            g2.drawRoundRect(LEFT_PAD, BAR_TOP, usableWidth, BAR_HEIGHT, 8, 8);

            // Draw slices up to visibleTime
            for (int i = 0; i < slices.size(); i++) {
                GanttSlice slice = slices.get(i);
                if (visibleTime <= slice.getStartTime()) {
                    continue;
                }

                int fullX = LEFT_PAD + (int) Math.round(slice.getStartTime() * tickScale);
                int effectiveEnd = Math.min(visibleTime, slice.getEndTime());
                int drawEndX = LEFT_PAD + (int) Math.round(effectiveEnd * tickScale);
                int drawW = Math.max(2, drawEndX - fullX);
                Rectangle hitRect = new Rectangle(fullX, BAR_TOP, drawW, BAR_HEIGHT);
                int boxIdx = sliceBounds.size();
                sliceBounds.add(hitRect);

                drawSlice(g2, slice, fullX, BAR_TOP, drawW, BAR_HEIGHT, boxIdx == hoveredIndex);
            }

            // Draw tick labels along bottom of timeline
            drawTicks(g2, slices, tickScale, totalTime);

            // Draw legend at bottom
            drawLegend(g2, slices);

            g2.dispose();
        }

        private void drawSlice(
                Graphics2D g2,
                GanttSlice slice,
                int x,
                int y,
                int w,
                int h,
                boolean hovered) {

            Shape clip = g2.getClip();
            RoundRectangle2D box = new RoundRectangle2D.Double(x, y, w, h, 6, 6);

            if (slice.isIdle()) {
                g2.setColor(Theme.BG_IDLE);
                g2.fill(box);
                // Diagonal hatching for CPU IDLE intervals
                g2.setClip(box);
                g2.setColor(new Color(148, 163, 184, 110));
                g2.setStroke(new BasicStroke(1.2f));
                for (int hx = x - h; hx < x + w + h; hx += 8) {
                    g2.drawLine(hx, y + h, hx + h, y);
                }
                g2.setClip(clip);
            } else {
                Color baseColor = Theme.colorForPid(slice.getPid());
                if (selectedPid != null && !selectedPid.equals(slice.getPid())) {
                    baseColor = new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 85);
                }
                g2.setColor(baseColor);
                g2.fill(box);
            }

            // Border & highlight
            boolean isSelected = !slice.isIdle() && slice.getPid().equals(selectedPid);
            if (hovered || isSelected) {
                g2.setColor(Theme.BG_HEADER);
                g2.setStroke(new BasicStroke(2.2f));
            } else {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.5f));
            }
            g2.draw(box);
            g2.setStroke(new BasicStroke(1.0f));

            // Center label inside slice
            Color textColor = slice.isIdle() ? Theme.TEXT_SECONDARY : Theme.contrastTextFor(Theme.colorForPid(slice.getPid()));
            if (!slice.isIdle() && selectedPid != null && !selectedPid.equals(slice.getPid())) {
                textColor = Theme.TEXT_PRIMARY;
            }
            g2.setColor(textColor);
            g2.setFont(Theme.FONT_BODY_BOLD);
            FontMetrics fm = g2.getFontMetrics();
            String label = slice.getPid();
            int textW = fm.stringWidth(label);
            if (w >= textW + 6) {
                int tx = x + (w - textW) / 2;
                int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent() - (w >= 38 ? 6 : 0);
                g2.drawString(label, tx, ty);

                if (w >= 38) {
                    g2.setFont(Theme.FONT_SUBTITLE);
                    FontMetrics subFm = g2.getFontMetrics();
                    String dur = "(" + slice.getDuration() + "u)";
                    int dw = subFm.stringWidth(dur);
                    if (w >= dw + 6) {
                        g2.drawString(dur, x + (w - dw) / 2, ty + subFm.getHeight());
                    }
                }
            }
        }

        private void drawTicks(Graphics2D g2, List<GanttSlice> slices, double tickScale, int totalTime) {
            Set<Integer> boundaryTicks = new LinkedHashSet<>();
            boundaryTicks.add(0);
            for (GanttSlice slice : slices) {
                boundaryTicks.add(slice.getStartTime());
                boundaryTicks.add(slice.getEndTime());
            }
            boundaryTicks.add(totalTime);

            g2.setFont(Theme.FONT_MONO);
            FontMetrics fm = g2.getFontMetrics();
            int lastLabelRight = Integer.MIN_VALUE;
            int tickY = BAR_TOP + BAR_HEIGHT;

            for (int t : boundaryTicks) {
                int x = LEFT_PAD + (int) Math.round(t * tickScale);
                g2.setColor(Theme.BORDER_STRONG);
                g2.drawLine(x, tickY, x, tickY + 6);

                String text = String.valueOf(t);
                int tw = fm.stringWidth(text);
                int lx = x - tw / 2;
                if (lx > lastLabelRight + 4) {
                    g2.setColor(Theme.TEXT_PRIMARY);
                    g2.drawString(text, lx, tickY + 20);
                    lastLabelRight = lx + tw;
                }
            }
        }

        private void drawLegend(Graphics2D g2, List<GanttSlice> slices) {
            Set<String> seenPids = new LinkedHashSet<>();
            boolean hasIdle = false;
            for (GanttSlice s : slices) {
                if (s.isIdle()) {
                    hasIdle = true;
                } else {
                    seenPids.add(s.getPid());
                }
            }

            int maxRight = Math.max(getWidth(), getPreferredSize().width) - RIGHT_PAD;
            int x = LEFT_PAD;
            int y = BAR_TOP + BAR_HEIGHT + 36;
            g2.setFont(Theme.FONT_SUBTITLE);
            FontMetrics fm = g2.getFontMetrics();

            int rendered = 0;
            int totalItems = seenPids.size();
            for (String pid : seenPids) {
                int itemWidth = 26 + fm.stringWidth(pid);
                if (x + itemWidth > maxRight - (hasIdle ? 130 : 80) && rendered < totalItems) {
                    String more = "+" + (totalItems - rendered) + " more";
                    g2.setColor(Theme.TEXT_SECONDARY);
                    g2.drawString(more, x, y + 10);
                    x += fm.stringWidth(more) + 12;
                    break;
                }
                g2.setColor(Theme.colorForPid(pid));
                g2.fillRoundRect(x, y, 12, 12, 3, 3);
                g2.setColor(Theme.TEXT_PRIMARY);
                g2.drawString(pid, x + 16, y + 10);
                x += itemWidth;
                rendered++;
            }

            if (hasIdle && x + 55 <= maxRight) {
                g2.setColor(Theme.BG_IDLE);
                g2.fillRoundRect(x, y, 12, 12, 3, 3);
                g2.setColor(Theme.BORDER_STRONG);
                g2.drawRoundRect(x, y, 12, 12, 3, 3);
                g2.setColor(Theme.TEXT_SECONDARY);
                g2.drawString("IDLE", x + 16, y + 10);
            }
        }
    }
}

