package com.dreamapi.exceptions;

/**
 * Thrown when requested resource is not founded in database
 */


public class ResourceNotFoundException extends Exception {

    public ResourceNotFoundException(String message){
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause){
        super(message, cause);
    }
}
