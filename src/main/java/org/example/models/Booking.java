package org.example.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.helpers.enums.BookingStatus;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class Booking {
    private Long id;
    private Long clientId;
    private Long providerId;
    private String title;
    private String description;
    private BookingStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
