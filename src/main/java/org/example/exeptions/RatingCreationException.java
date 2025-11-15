package org.example.exeptions;

public class RatingCreationException extends RuntimeException {
    public RatingCreationException(String message) {
        super(message);
    }
}
