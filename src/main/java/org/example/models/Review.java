package org.example.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.helpers.enums.ReviewAuthorType;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class Review {
    private Long id;
    private Long authorId;
    private Long targetUserId;
    private ReviewAuthorType authorType;
    private String reviewText;
    private LocalDateTime createdAt;
}
