package org.example.helpers.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.helpers.enums.BookingStatus;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class BookingWithProvider {
    private Long id;
    private Long clientId;
    private Long providerId;
    private String providerLogin;
    private String providerPhoneNumber;
    private String providerTelegram;
    private String title;
    private String description;
    private BookingStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private Integer rating;
    private Long reviewId;
}
