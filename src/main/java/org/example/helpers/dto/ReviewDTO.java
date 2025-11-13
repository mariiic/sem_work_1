package org.example.helpers.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.helpers.enums.ReviewAuthorType;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ReviewDTO {
    private Long id;
    private Long authorId;
    private String authorLogin;
    private Long targetUserId;
    private ReviewAuthorType authorType;
    private String reviewText;
    private LocalDateTime createdAt;
}
