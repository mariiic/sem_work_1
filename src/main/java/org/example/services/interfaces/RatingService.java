package org.example.services.interfaces;

import org.example.helpers.dto.ProviderDTO;

import java.util.List;
import java.util.Map;

public interface RatingService {
    void addRating(Long bookingId, Integer rating);
    Double getAverageRatingByProviderId(Long providerId);
    Map<Long, Double> getProvidersAverageRating(List<ProviderDTO> providers);
}
