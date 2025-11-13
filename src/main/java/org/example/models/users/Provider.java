package org.example.models.users;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Duration;

@Getter
@AllArgsConstructor
public class Provider {
    private Long userId;
    private Long serviceTypeId;
    private String description;
    private Integer minPrice;
    private Integer maxPrice;
}
