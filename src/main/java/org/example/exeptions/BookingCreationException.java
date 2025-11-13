package org.example.exeptions;

public class BookingCreationException extends RuntimeException {
    public BookingCreationException(String message) {
        super(message);
    }
}
