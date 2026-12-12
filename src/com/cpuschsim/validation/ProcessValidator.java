package com.cpuschsim.validation;

import com.cpuschsim.model.ProcessInput;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Validates raw GUI/CLI inputs and process collections before scheduling.
 */
public final class ProcessValidator {

    private static final int MAX_PID_LENGTH = 16;
    private static final int MAX_TIME_VALUE = 100_000;

    private ProcessValidator() {
        // Utility class
    }

    /**
     * Parses and validates process form fields, checking for duplicate PIDs.
     *
     * @param pidText           raw Process ID text
     * @param arrivalText       raw Arrival Time text
     * @param burstText         raw Burst Time text
     * @param priorityText      raw Priority text
     * @param existingProcesses current list of processes in the table
     * @param editingIndex      row index being edited, or -1 if adding a new process
     * @return validated ProcessInput
     * @throws ValidationException if any field is invalid or PID collides
     */
    public static ProcessInput parseAndValidate(
            String pidText,
            String arrivalText,
            String burstText,
            String priorityText,
            List<ProcessInput> existingProcesses,
            int editingIndex) {

        String pid = pidText == null ? "" : pidText.trim();
        if (pid.isEmpty()) {
            throw new ValidationException("Process ID is required (e.g., P1).");
        }
        if (pid.length() > MAX_PID_LENGTH) {
            throw new ValidationException("Process ID must be at most " + MAX_PID_LENGTH + " characters.");
        }
        if (pid.chars().anyMatch(Character::isWhitespace)) {
            throw new ValidationException("Process ID must not contain spaces.");
        }
        if ("IDLE".equalsIgnoreCase(pid)) {
            throw new ValidationException("'IDLE' is reserved and cannot be used as a Process ID.");
        }

        int arrivalTime = parseNonNegativeInt(arrivalText, "Arrival Time");
        int burstTime = parsePositiveInt(burstText, "Burst Time");
        int priority = parseNonNegativeInt(priorityText, "Priority");

        if (existingProcesses != null) {
            for (int i = 0; i < existingProcesses.size(); i++) {
                if (i == editingIndex) {
                    continue;
                }
                if (existingProcesses.get(i).getPid().equalsIgnoreCase(pid)) {
                    throw new ValidationException(
                            "Duplicate Process ID '" + pid + "'. Each process must have a unique ID.");
                }
            }
        }

        int order = editingIndex >= 0 ? editingIndex : (existingProcesses == null ? 0 : existingProcesses.size());
        return new ProcessInput(pid, arrivalTime, burstTime, priority, order);
    }

    /**
     * Validates and parses a Round Robin time quantum string.
     *
     * @param quantumText raw quantum input
     * @return positive integer time quantum (>= 1)
     */
    public static int validateTimeQuantum(String quantumText) {
        return parsePositiveInt(quantumText, "Time Quantum");
    }

    /**
     * Validates a complete list of processes before running a scheduler.
     *
     * @param processes list of processes to validate
     */
    public static void validateProcessList(List<ProcessInput> processes) {
        if (processes == null || processes.isEmpty()) {
            throw new ValidationException("Please add at least one process before running the simulation.");
        }
        Set<String> seenPids = new HashSet<>();
        for (ProcessInput process : processes) {
            if (process == null) {
                throw new ValidationException("Process list contains a null entry.");
            }
            String normalized = process.getPid().toUpperCase(Locale.ROOT);
            if (!seenPids.add(normalized)) {
                throw new ValidationException("Duplicate Process ID detected: " + process.getPid());
            }
        }
    }

    private static int parseNonNegativeInt(String raw, String fieldName) {
        int val = parseStrictInt(raw, fieldName);
        if (val < 0) {
            throw new ValidationException(fieldName + " must be 0 or greater.");
        }
        if (val > MAX_TIME_VALUE) {
            throw new ValidationException(fieldName + " must not exceed " + MAX_TIME_VALUE + ".");
        }
        return val;
    }

    private static int parsePositiveInt(String raw, String fieldName) {
        int val = parseStrictInt(raw, fieldName);
        if (val <= 0) {
            throw new ValidationException(fieldName + " must be at least 1.");
        }
        if (val > MAX_TIME_VALUE) {
            throw new ValidationException(fieldName + " must not exceed " + MAX_TIME_VALUE + ".");
        }
        return val;
    }

    private static int parseStrictInt(String raw, String fieldName) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw new ValidationException(fieldName + " must be a valid whole integer.");
        }
    }
}

