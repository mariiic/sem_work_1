package org.example.services.impl;

import org.example.exeptions.AccessException;
import org.example.exeptions.DuplicateReviewException;
import org.example.helpers.dto.ProviderDTO;
import org.example.helpers.enums.BookingStatus;
import org.example.models.Booking;
import org.example.models.Rating;
import org.example.repositories.bookings.BookingRepository;
import org.example.repositories.ratings.RatingRepository;
import org.example.services.interfaces.RatingService;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class RatingServiceImpl implements RatingService {
    private RatingRepository ratingRepository;
    private BookingRepository bookingRepository;

    public RatingServiceImpl(RatingRepository ratingRepository, BookingRepository bookingRepository) {
        this.ratingRepository = ratingRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    public void addRating(Long bookingId, Integer rating) {
        Booking booking = bookingRepository.getBookingById(bookingId);
        Optional<Rating> ratingOpt = ratingRepository.getRatingByBookingId(bookingId);
        if (ratingOpt.isPresent()){
            throw new DuplicateReviewException("Оценка на данную услугу уже поставлена");
        } else if (booking.getStatus() != BookingStatus.COMPLETED){
            throw new AccessException("Заказ ещё в работе. Поставьте оценку, когда он будет завершён!");
        }
        Rating rating1 = new Rating(null, bookingId, rating);
        ratingRepository.addRating(rating1);
    }

    @Override
    public Double getAverageRatingByProviderId(Long providerId) {
        List<Integer> ratings = ratingRepository.getRatingsByUserId(providerId).stream().map(rating -> rating.getRating()).collect(Collectors.toList());
        Double average = ratings.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
        if(average.equals(0.0)){
            return null;
        }
        return Math.round(average * 10) / 10.0;
    }

    @Override
    public Map<Long, Double> getProvidersAverageRating(List<ProviderDTO> providers) {
        Set<Long> providerIds = providers.stream()
                .map(ProviderDTO::getUserId)
                .collect(Collectors.toSet());
        Map<Long, Double> allProvidersRatings = ratingRepository.getAllProvidersAverageRating();
        Map<Long, Double> providersRatings = allProvidersRatings.entrySet()
                .stream().filter(entry -> providerIds.contains(entry.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        return providersRatings;
    }
}
