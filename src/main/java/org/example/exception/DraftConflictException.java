package org.example.exception;

public class DraftConflictException extends RuntimeException {

    public DraftConflictException() {
        super("Draft has been modified by another request");
    }

    public DraftConflictException(Throwable cause) {
        super("Draft has been modified by another request", cause);
    }
}