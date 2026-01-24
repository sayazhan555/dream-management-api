package com.dreamapi.exceptions;
/**
 * Thrown when user input is invalid
 * Base class for input-related exceptions
 */

public class InvalidInputException extends Exception {

    public InvalidInputException(String message){
        super(message);
    }

    public InvalidInputException(String message, Throwable cause){
        super(message, cause);
    }
}

