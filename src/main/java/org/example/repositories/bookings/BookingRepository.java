package org.example.repositories.bookings;

import org.example.helpers.dto.BookingWithClient;
import org.example.helpers.dto.BookingWithProvider;
import org.example.helpers.enums.BookingStatus;
import org.example.helpers.enums.ReviewAuthorType;
import org.example.models.Booking;

import javax.annotation.Nonnull;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository {
    void createBooking(@Nonnull Booking booking);
    @Nonnull
    List<BookingWithClient> getBookingsWithClientByProviderId(Long providerId);
    List<BookingWithProvider> getBookingsWithProviderByUserId(Long userId);
    void deleteBookingById(@Nonnull Long bookingId);
    void updateBookingById(Long bookingId, BookingStatus status);
    BookingWithProvider getBookingWithProviderById(Long id);
    Booking getBookingById(Long bookingId);
    Boolean existsCompletedBookingBetweenUsers(Long clientId, Long providerId);
}
