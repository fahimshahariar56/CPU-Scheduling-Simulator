package com.cpuschsim;

import com.cpuschsim.service.SampleDataProvider;
import com.cpuschsim.service.SimulationService.AlgorithmType;
import com.cpuschsim.ui.ComparisonChartPanel;
import com.cpuschsim.ui.GanttChartPanel;
import com.cpuschsim.ui.MainFrame;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JSlider;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Automated Swing GUI end-to-end verification suite exercising real UI widgets:
 * process CRUD, invalid-input error dialogs, presets, algorithm selection,
 * simulation synchronization, comparison tab, AWT Gantt pixel rendering, and timeline controls.
 */
public final class GuiAutomationTestSuite {

    private static int guiPassed = 0;

    public static void main(String[] args) throws Exception {
        String evidenceDir = args.length > 0 ? args[0] : "test-evidence";
        new File(evidenceDir).mkdirs();

        System.out.println("=== CPU Scheduling Simulator: Swing GUI Automation Suite ===");
        if (GraphicsEnvironment.isHeadless()) {
            throw new IllegalStateException("Headless environment detected; cannot launch MainFrame.");
        }

        AtomicReference<Throwable> failure = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            MainFrame frame = null;
            try {
                frame = new MainFrame();
                frame.setVisible(true);
                frame.validate();

                // Locate interactive Swing components from the live frame hierarchy
                List<JTextField> fields = findAll(frame, JTextField.class);
                // Order in ProcessPanel: pidField, arrivalField, burstField, priorityField, quantumField
                JTextField pidField = fields.get(0);
                JTextField arrivalField = fields.get(1);
                JTextField burstField = fields.get(2);
                JTextField priorityField = fields.get(3);
                JTextField quantumField = fields.get(4);

                JButton addBtn = findButton(frame, "Add");
                JButton updateBtn = findButton(frame, "Update");
                JButton deleteBtn = findButton(frame, "Delete");
                JButton clearAllBtn = findButton(frame, "Clear All");
                JButton loadPresetBtn = findButton(frame, "Load Preset");
                JButton runBtn = findButton(frame, "Run Simulation");
                JButton compareBtn = findButton(frame, "Compare All 4");

                JButton playBtn = findButton(frame, "Play");
                JButton stepBtn = findButton(frame, "Step");
                JButton resetBtn = findButton(frame, "Reset");

                List<JTable> tables = findAll(frame, JTable.class);
                JTable queueTable = tables.get(0);
                JTable metricsTable = tables.get(1);
                JTable comparisonTable = tables.get(2);

                @SuppressWarnings("unchecked")
                JComboBox<SampleDataProvider.Preset> presetCombo =
                        (JComboBox<SampleDataProvider.Preset>) findAll(frame, JComboBox.class).get(0);
                @SuppressWarnings("unchecked")
                JComboBox<AlgorithmType> algCombo =
                        (JComboBox<AlgorithmType>) findAll(frame, JComboBox.class).get(1);

                JTabbedPane tabs = findAll(frame, JTabbedPane.class).get(0);
                GanttChartPanel ganttPanel = findAll(frame, GanttChartPanel.class).get(0);
                ComparisonChartPanel compChartPanel = findAll(frame, ComparisonChartPanel.class).get(0);
                JSlider timelineSlider = findAll(ganttPanel, JSlider.class).get(0);

                // GUI-01: Startup state & initial Gantt rendering
                assertEq(5, queueTable.getRowCount(), "Startup queue rows");
                assertEq(5, metricsTable.getRowCount(), "Startup metrics rows");
                assertEq(4, comparisonTable.getRowCount(), "Startup comparison rows");
                assertTrue(!updateBtn.isEnabled(), "Update initially disabled");
                assertTrue(!deleteBtn.isEnabled(), "Delete initially disabled");
                assertHasColoredGanttPixels(ganttPanel);
                recordPass("GUI-01", "Startup state & initial Gantt rendering");

                // GUI-02: Preset switching (Idle CPU Gaps & Arrival Ties)
                presetCombo.setSelectedItem(SampleDataProvider.Preset.IDLE_AND_TIES);
                loadPresetBtn.doClick();
                frame.validate();
                assertEq(4, queueTable.getRowCount(), "Preset IDLE_AND_TIES queue rows");
                assertEq(4, metricsTable.getRowCount(), "Preset IDLE_AND_TIES metrics rows");
                assertHasColoredGanttPixels(ganttPanel);
                captureWindow(frame, new File(evidenceDir, "gui_idle_ties.png"));
                recordPass("GUI-02", "Preset loading & Idle/Ties Gantt rendering");

                // GUI-03: Clear All empties queue, metrics, and comparison
                clearAllBtn.doClick();
                frame.validate();
                assertEq(0, queueTable.getRowCount(), "Queue cleared");
                assertEq(0, metricsTable.getRowCount(), "Metrics cleared");
                assertEq(0, comparisonTable.getRowCount(), "Comparison cleared");
                recordPass("GUI-03", "Clear All synchronizes queue, metrics, and comparison");

                // GUI-04: Add processes (P1, P2, P3)
                setForm(pidField, arrivalField, burstField, priorityField, "P1", "0", "5", "2");
                addBtn.doClick();
                setForm(pidField, arrivalField, burstField, priorityField, "P2", "1", "3", "1");
                addBtn.doClick();
                setForm(pidField, arrivalField, burstField, priorityField, "P3", "2", "2", "3");
                addBtn.doClick();
                assertEq(3, queueTable.getRowCount(), "3 processes added");
                recordPass("GUI-04", "Add processes via form & queue table");

                // GUI-05: Invalid inputs trigger modal validation dialog & leave queue intact
                setForm(pidField, arrivalField, burstField, priorityField, "P4", "0", "0", "1");
                String burstErr = clickAndCaptureDialogError(addBtn);
                assertTrue(burstErr.contains("Burst Time"), "Zero BT error shown: " + burstErr);
                assertEq(3, queueTable.getRowCount(), "Queue unchanged after invalid BT");

                setForm(pidField, arrivalField, burstField, priorityField, "p1", "0", "3", "1");
                String dupErr = clickAndCaptureDialogError(addBtn);
                assertTrue(dupErr.contains("Duplicate"), "Duplicate PID error shown: " + dupErr);
                assertEq(3, queueTable.getRowCount(), "Queue unchanged after duplicate PID");
                recordPass("GUI-05", "Invalid input & duplicate PID error dialog handling");

                // GUI-06: Edit selected process (P2 BT 3 -> 6)
                queueTable.setRowSelectionInterval(1, 1);
                assertTrue(updateBtn.isEnabled(), "Update enabled on row select");
                assertTrue(deleteBtn.isEnabled(), "Delete enabled on row select");
                burstField.setText("6");
                updateBtn.doClick();
                assertEq("6", String.valueOf(queueTable.getValueAt(1, 2)), "Updated P2 burst time");
                recordPass("GUI-06", "Edit selected process updates queue row");

                // GUI-07: Delete selected process (P3)
                queueTable.setRowSelectionInterval(2, 2);
                deleteBtn.doClick();
                assertEq(2, queueTable.getRowCount(), "Queue reduced to 2 after delete");
                assertTrue(!updateBtn.isEnabled(), "Update disabled after delete");
                recordPass("GUI-07", "Delete process removes row & resets button states");

                // GUI-08: Run Round Robin (P1[0,5], P2[1,6], Q=2) -> independent expected:
                // P1[0->2], P2[2->4], P1[4->6], P2[6->8], P1[8->9], P2[9->11]
                // P1: CT=9, TAT=9, WT=4, RT=0 | P2: CT=11, TAT=10, WT=4, RT=1 | AvgWT=4.00, AvgTAT=9.50
                algCombo.setSelectedItem(AlgorithmType.ROUND_ROBIN);
                quantumField.setText("2");
                runBtn.doClick();
                frame.validate();
                assertEq(0, tabs.getSelectedIndex(), "Run Simulation opens Simulation tab");
                assertEq(2, metricsTable.getRowCount(), "Metrics row count matches 2 remaining processes");
                assertEq("9", String.valueOf(metricsTable.getValueAt(0, 5)), "P1 CT=9");
                assertEq("4", String.valueOf(metricsTable.getValueAt(0, 7)), "P1 WT=4");
                assertEq("11", String.valueOf(metricsTable.getValueAt(1, 5)), "P2 CT=11");
                assertEq("4", String.valueOf(metricsTable.getValueAt(1, 7)), "P2 WT=4");
                assertHasColoredGanttPixels(ganttPanel);
                captureWindow(frame, new File(evidenceDir, "gui_rr_tab0.png"));
                recordPass("GUI-08", "Round Robin simulation & Metrics/Gantt synchronization");

                // GUI-09: Timeline controls (Reset -> Step -> Play/Pause -> Full)
                assertEq(11, timelineSlider.getValue(), "Slider starts at totalTime=11");
                resetBtn.doClick();
                assertEq(0, timelineSlider.getValue(), "Reset moves slider to 0");
                stepBtn.doClick();
                assertEq(2, timelineSlider.getValue(), "Step advances to first slice end=2");
                playBtn.doClick();
                assertEq("Pause", playBtn.getText(), "Play toggles button to Pause");
                playBtn.doClick();
                assertEq("Play", playBtn.getText(), "Pause toggles button back to Play");
                timelineSlider.setValue(11);
                recordPass("GUI-09", "Interactive Gantt timeline controls (Reset/Step/Play/Pause)");

                // GUI-10: Compare All 4 algorithms & render Comparison tab
                compareBtn.doClick();
                frame.validate();
                assertEq(1, tabs.getSelectedIndex(), "Compare All 4 switches to Comparison tab");
                assertEq(4, comparisonTable.getRowCount(), "Comparison table shows all 4 algorithms");
                assertTrue(compChartPanel.getWidth() > 0 && compChartPanel.getHeight() > 0, "Chart panel sized");
                captureWindow(frame, new File(evidenceDir, "gui_compare_tab1.png"));
                recordPass("GUI-10", "Compare All 4 table & AWT bar/Gantt charts");

                System.out.println("SUMMARY: " + guiPassed + "/" + guiPassed + " GUI Automation Test Cases PASSED.");
            } catch (Throwable t) {
                failure.set(t);
            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });

        if (failure.get() != null) {
            throw new AssertionError("GUI automation failed", failure.get());
        }
    }

    private static void setForm(
            JTextField pid, JTextField at, JTextField bt, JTextField pr,
            String pVal, String atVal, String btVal, String prVal) {
        pid.setText(pVal);
        at.setText(atVal);
        bt.setText(btVal);
        pr.setText(prVal);
    }

    private static String clickAndCaptureDialogError(JButton trigger) {
        AtomicReference<String> captured = new AtomicReference<>("");
        Timer autoDismiss = new Timer(40, e -> {
            for (Window w : Window.getWindows()) {
                if (w instanceof JDialog d && d.isShowing() && d.isModal()) {
                    JOptionPane pane = findFirst(d, JOptionPane.class);
                    if (pane != null && pane.getMessage() != null) {
                        captured.set(pane.getMessage().toString());
                    }
                    JButton ok = findButton(d, "OK");
                    if (ok != null) {
                        ok.doClick();
                    } else {
                        d.dispose();
                    }
                    ((Timer) e.getSource()).stop();
                    break;
                }
            }
        });
        autoDismiss.setRepeats(true);
        autoDismiss.start();
        trigger.doClick();
        autoDismiss.stop();
        return captured.get();
    }

    private static void assertHasColoredGanttPixels(GanttChartPanel panel) {
        BufferedImage img = new BufferedImage(
                Math.max(800, panel.getWidth()), Math.max(260, panel.getHeight()), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        panel.paintAll(g2);
        g2.dispose();
        for (int y = 55; y < 145; y++) {
            for (int x = 35; x < img.getWidth() - 35; x++) {
                int rgb = img.getRGB(x, y) & 0x00FFFFFF;
                if (rgb != 0x00FFFFFF && rgb != 0x00F8FAFC && rgb != 0x00DAE2ED) {
                    return;
                }
            }
        }
        throw new AssertionError("GanttChartPanel painted no visible process/idle bar pixels.");
    }

    private static void captureWindow(MainFrame frame, File target) throws Exception {
        BufferedImage img = new BufferedImage(frame.getWidth(), frame.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        frame.paintAll(g2);
        g2.dispose();
        ImageIO.write(img, "png", target);
    }

    private static JButton findButton(Container root, String text) {
        for (JButton b : findAll(root, JButton.class)) {
            if (text.equals(b.getText())) {
                return b;
            }
        }
        return null;
    }

    private static <T extends Component> T findFirst(Container root, Class<T> type) {
        List<T> all = findAll(root, type);
        return all.isEmpty() ? null : all.get(0);
    }

    private static <T extends Component> List<T> findAll(Container root, Class<T> type) {
        List<T> found = new ArrayList<>();
        collect(root, type, found);
        return found;
    }

    private static <T extends Component> void collect(Container root, Class<T> type, List<T> out) {
        for (Component c : root.getComponents()) {
            if (type.isInstance(c)) {
                out.add(type.cast(c));
            }
            if (c instanceof Container sub) {
                collect(sub, type, out);
            }
        }
    }

    private static void recordPass(String id, String desc) {
        guiPassed++;
        System.out.println("[PASS] " + id + " | " + desc);
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("GUI assertion failed: " + msg);
        }
    }

    private static void assertEq(int expected, int actual, String msg) {
        if (expected != actual) {
            throw new AssertionError(msg + " - expected " + expected + " but got " + actual);
        }
    }

    private static void assertEq(String expected, String actual, String msg) {
        if (!expected.equals(actual)) {
            throw new AssertionError(msg + " - expected '" + expected + "' but got '" + actual + "'");
        }
    }
}

