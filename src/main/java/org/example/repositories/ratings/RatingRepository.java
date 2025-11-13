package org.example.repositories.ratings;

import org.example.models.Rating;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface RatingRepository {
    void addRating(Rating rating);
    List<Rating> getRatingsByUserId(Long userId);
    Optional<Rating> getRatingByBookingId(Long bookingId);
    Map<Long, Double> getAllProvidersAverageRating();
}
