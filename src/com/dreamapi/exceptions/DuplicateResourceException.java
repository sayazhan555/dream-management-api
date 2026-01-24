package com.dreamapi.exceptions;

/**
 * Thrown when trying to create a resource that already exists
 * EXTENDS InvalidInputException(inheritance requirement)
 */

public class DuplicateResourceException extends InvalidInputException{

    public DuplicateResourceException(String message){
        super(message);
    }

    public DuplicateResourceException(String message, Throwable cause){
        super(message, cause);
    }
}
