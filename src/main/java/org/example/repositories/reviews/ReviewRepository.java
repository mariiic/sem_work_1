package org.example.repositories.reviews;

import org.example.helpers.dto.ReviewDTO;
import org.example.helpers.enums.ReviewAuthorType;
import org.example.models.Review;

import java.util.List;

public interface ReviewRepository {
    void addReview(Review review);
    List<ReviewDTO> getReviewsWithAuthorLoginByAuthorType(Long userId, ReviewAuthorType reviewAuthorType);
    Review getReviewById(Long reviewId);
    void deleteReviewById(Long reviewId);
    Boolean existsReviewBetweenUsers(Long authorId, Long targetUserId, String authorType);
}
