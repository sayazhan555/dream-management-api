package com.dreamapi.exceptions;

/**
 * Thrown when database operation fails
 * Wraps SQLException for better error handling
 */
public class DatabaseOperationException extends Exception{

    public DatabaseOperationException (String message){
        super(message);
    }

    public DatabaseOperationException (String message, Throwable cause){
        super(message, cause);
    }
}
    