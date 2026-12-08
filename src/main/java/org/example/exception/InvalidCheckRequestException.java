package org.example.exception;

public class InvalidCheckRequestException extends IllegalArgumentException {

    public InvalidCheckRequestException(String message) {
        super(message);
    }
}
