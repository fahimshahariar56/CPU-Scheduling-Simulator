package com.cpuschsim;

import com.cpuschsim.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for the CPU Scheduling Simulator.
 */
public final class Main {

    private Main() {
        // Entry point
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to default Swing Look & Feel
            }
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}

