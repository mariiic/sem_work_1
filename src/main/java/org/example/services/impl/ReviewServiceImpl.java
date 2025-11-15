package org.example.services.impl;

import org.example.exeptions.AccessException;
import org.example.exeptions.BookingCreationException;
import org.example.exeptions.ReviewCreationException;
import org.example.helpers.dto.ReviewDTO;
import org.example.helpers.enums.ReviewAuthorType;
import org.example.models.Review;
import org.example.repositories.bookings.BookingRepository;
import org.example.repositories.reviews.ReviewRepository;
import org.example.services.interfaces.ReviewService;

import java.time.LocalDateTime;
import java.util.List;

public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;

    public ReviewServiceImpl(ReviewRepository reviewRepository, BookingRepository bookingRepository) {
        this.reviewRepository = reviewRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    public void createReviewOnClient(Long authorId, Long targetUserId, String reviewText) {
        if (bookingRepository.existsCompletedBookingBetweenUsers(targetUserId, authorId)){
            if (reviewRepository.existsReviewBetweenUsers(authorId, targetUserId, ReviewAuthorType.CLIENT.getType())){
                throw new ReviewCreationException("Вы уже сотавляли отзыв на этого клиента");
            }
            Review review = new Review(null, authorId, targetUserId, ReviewAuthorType.PROVIDER, reviewText, LocalDateTime.now());
            reviewRepository.addReview(review);
        } else {
            throw new ReviewCreationException("Нет связанных с этим пользователем услуг");
        }
    }

    @Override
    public void createReviewOnProvider(Long authorId, Long targetUserId, String reviewText) {
        if (bookingRepository.existsCompletedBookingBetweenUsers(authorId, targetUserId)){
            if (reviewRepository.existsReviewBetweenUsers(authorId, targetUserId, ReviewAuthorType.CLIENT.getType())){
                throw new ReviewCreationException("Вы уже сотавляли отзыв на этого исполнителя");
            }
            Review review = new Review(null, authorId, targetUserId, ReviewAuthorType.CLIENT, reviewText, LocalDateTime.now());
            reviewRepository.addReview(review);
        } else {
            throw new ReviewCreationException("Нет связанных с этим пользователем услуг");
        }
    }

    @Override
    public List<ReviewDTO> getReviewsOnClientById(Long userId) {
        return reviewRepository.getReviewsWithAuthorLoginByAuthorType(userId, ReviewAuthorType.PROVIDER);
    }

    @Override
    public List<ReviewDTO> getReviewsOnProviderById(Long providerId) {
        return reviewRepository.getReviewsWithAuthorLoginByAuthorType(providerId, ReviewAuthorType.CLIENT);
    }

    @Override
    public void deleteReviewById(Long reviewId, Long currentUserId) {
        Review review = reviewRepository.getReviewById(reviewId);
        if (!review.getAuthorId().equals(currentUserId)){
            throw new AccessException("Можно удалять только свои отзывы");
        }
        reviewRepository.deleteReviewById(reviewId);
    }
}
