package com.cpuschsim.service;

import com.cpuschsim.model.ProcessInput;

import java.util.List;

/**
 * Provides curated Operating Systems Lab sample workloads for rapid testing
 * and demonstration (all outputs are computed dynamically at runtime).
 */
public final class SampleDataProvider {

    public enum Preset {
        STANDARD_MIX("Standard OS Lab Mix (5 Processes)"),
        IDLE_AND_TIES("Idle CPU Gaps & Arrival Ties"),
        CONVOY_EFFECT("Convoy Effect (FCFS vs SJF)"),
        PRIORITY_RR_MIX("Priority & Round Robin Showcase");

        private final String label;

        Preset(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private SampleDataProvider() {
        // Utility class
    }

    /**
     * Returns a fresh list of sample processes for the selected preset.
     */
    public static List<ProcessInput> getPreset(Preset preset) {
        return switch (preset) {
            case STANDARD_MIX -> List.of(
                    new ProcessInput("P1", 0, 7, 2, 0),
                    new ProcessInput("P2", 2, 4, 1, 1),
                    new ProcessInput("P3", 4, 1, 3, 2),
                    new ProcessInput("P4", 5, 4, 2, 3),
                    new ProcessInput("P5", 6, 3, 4, 4)
            );
            case IDLE_AND_TIES -> List.of(
                    new ProcessInput("P1", 2, 4, 2, 0),
                    new ProcessInput("P2", 2, 3, 1, 1),
                    new ProcessInput("P3", 10, 5, 3, 2),
                    new ProcessInput("P4", 10, 2, 1, 3)
            );
            case CONVOY_EFFECT -> List.of(
                    new ProcessInput("P1", 0, 24, 3, 0),
                    new ProcessInput("P2", 1, 3, 1, 1),
                    new ProcessInput("P3", 2, 3, 2, 2)
            );
            case PRIORITY_RR_MIX -> List.of(
                    new ProcessInput("P1", 0, 6, 3, 0),
                    new ProcessInput("P2", 1, 4, 1, 1),
                    new ProcessInput("P3", 2, 5, 4, 2),
                    new ProcessInput("P4", 3, 2, 0, 3),
                    new ProcessInput("P5", 4, 3, 2, 4)
            );
        };
    }
}

