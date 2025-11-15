package org.example.helpers.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.helpers.enums.BookingStatus;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class BookingWithClient {
    private Long id;
    private Long clientId;
    private Long providerId;
    private String clientLogin;
    private String clientPhoneNumber;
    private String clientTelegram;
    private String title;
    private String description;
    private BookingStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private Integer rating;
    private Long reviewId;
}
