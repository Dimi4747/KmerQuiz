package com.example.kmerquiz.services.exceptions;

public class RessourceNotFoundException extends RuntimeException {
    public RessourceNotFoundException(String message) {
        super(message);
    }

    public RessourceNotFoundException(String message, String detail) {
        super(message + ": " + detail);
    }

    public RessourceNotFoundException(String resourceName, String identifierName, Long identifier) {
        super(resourceName + " not found: " + identifierName + "=" + identifier);
    }

    public RessourceNotFoundException(String resourceName, String identifierName, String identifier) {
        super(resourceName + " not found: " + identifierName + "=" + identifier);
    }
}
