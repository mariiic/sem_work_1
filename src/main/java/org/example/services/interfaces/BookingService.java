package org.example.services.interfaces;

import org.example.helpers.dto.BookingWithClient;
import org.example.helpers.dto.BookingWithProvider;
import org.example.helpers.enums.BookingStatus;
import org.example.models.Booking;

import java.util.List;
import java.util.Map;

public interface BookingService {
    void createBooking(Long clientId, Long providerId, String title, String description);
    Map<BookingStatus, List<BookingWithClient>> getBookingsWithClientByProviderId(Long providerId);
    Map<BookingStatus, List<BookingWithProvider>> getBookingsWithProviderByUserId(Long userId);
    Booking getBookingById(Long id);
    BookingWithProvider getBookingWithProviderById(Long id);
    void changeBookingStatusById(Long bookingId, BookingStatus status);
    void deleteBookingById(Long bookingId);
}
