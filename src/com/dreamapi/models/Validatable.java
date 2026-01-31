package com.dreamapi.models;
import com.dreamapi.exceptions.InvalidInputException;

/**
 * Interface for objects that can validate themselves
 */
public interface Validatable {

    /**
     * Validates the object's state
     * @return true if valid, false otherwise
     */
    boolean isValid();

    // DEFAULT метод (реализация внутри интерфейса)
    default void validate() throws InvalidInputException{
        if (!isValid()) {
            throw new InvalidInputException(getValidationError());
        }
    }

    /**
     * Gets validation error message if invalid
     *  @return error message or null if valid
     */
    String getValidationError();

    // STATIC метод
    static boolean isNullOrBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

}
