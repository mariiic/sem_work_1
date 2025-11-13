package org.example.services.interfaces;

import org.example.helpers.dto.ReviewDTO;

import java.util.List;

public interface ReviewService {
    void createReviewOnClient(Long authorId, Long targetUserId, String reviewText);
    void createReviewOnProvider(Long authorId, Long targetUserId, String reviewText);
    List<ReviewDTO> getReviewsOnClientById(Long userId);
    List<ReviewDTO> getReviewsOnProviderById(Long providerId);
    void deleteReviewById(Long reviewId, Long currentUserId);
}
