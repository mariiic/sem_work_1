package org.example.helpers.enums;

import lombok.Getter;

@Getter
public enum BookingStatus {
    REQUEST("REQUEST"),
    REJECTED("REJECTED"),
    WORKING("WORKING"),
    COMPLETED("COMPLETED");

    private String status;

    BookingStatus(String status) {
        this.status = status;
    }
}
