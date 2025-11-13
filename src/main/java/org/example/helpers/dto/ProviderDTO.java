package org.example.helpers.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Duration;

@Getter
@AllArgsConstructor
public class ProviderDTO {
    private Long userId;
    private Long serviceTypeId;
    private String description;
    private Integer minPrice;
    private Integer maxPrice;
    private String login;
    private String telegram;
    private String phoneNumber;
    private Double averageRating;
}
