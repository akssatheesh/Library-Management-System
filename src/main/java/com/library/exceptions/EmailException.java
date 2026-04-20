package com.library.exceptions;

@SuppressWarnings("serial")
public class EmailException extends Exception {
    public EmailException(String message) {
        super(message);
    }
}