package org.example.exeptions;

public class DeleteObjectException extends RuntimeException {
    public DeleteObjectException(String message) {
        super(message);
    }
}
