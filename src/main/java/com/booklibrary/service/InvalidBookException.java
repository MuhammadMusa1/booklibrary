package com.booklibrary.service;

/** A book request that passed field validation but breaks a business rule. The message is safe to show to clients. */
public class InvalidBookException extends RuntimeException {

    public InvalidBookException(String message) {
        super(message);
    }
}
