package com.dreamapi.models;
import java.util.Map;

/**
 * Interface for objects that can validate themselves
 */
public interface Validatable {

    /**
     * Validates the object's state
     * @return true if valid, false otherwise
     */
    boolean isValid();

    /**
     * Gets validation error message if invalid
     *  @return error message or null if valid
     */
    String getValidationError();

}
