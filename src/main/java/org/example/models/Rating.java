package org.example.models;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Rating {
    private Long id;
    private Long bookingId;
    private Integer rating;
}
