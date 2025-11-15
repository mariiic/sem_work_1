package org.example.exeptions;

public class ReviewCreationException extends RuntimeException {
    public ReviewCreationException(String message) {
        super(message);
    }
}
