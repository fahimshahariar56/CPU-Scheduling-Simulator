package com.cpuschsim.validation;

/**
 * Exception thrown when user-supplied process parameters or simulation
 * configuration fail validation rules.
 */
public class ValidationException extends IllegalArgumentException {

    /**
     * Constructs a new ValidationException with a descriptive message.
     *
     * @param message human-readable explanation of the validation failure
     */
    public ValidationException(String message) {
        super(message);
    }
}

