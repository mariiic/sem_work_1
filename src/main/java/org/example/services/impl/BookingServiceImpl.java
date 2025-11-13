package org.example.services.impl;

import org.example.exeptions.DeleteObjectException;
import org.example.exeptions.FormValidationException;
import org.example.helpers.dto.BookingWithClient;
import org.example.helpers.dto.BookingWithProvider;
import org.example.helpers.enums.BookingStatus;
import org.example.models.Booking;
import org.example.repositories.bookings.BookingRepository;
import org.example.services.interfaces.BookingService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;

    public BookingServiceImpl(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @Override
    public void createBooking(Long clientId, Long providerId, String title, String description) {
        if (title == null || description == null){
            throw new FormValidationException("Все поля должны быть заполнены");
        }
        Booking booking = new Booking(null, clientId, providerId, title, description, BookingStatus.REQUEST, LocalDateTime.now(), null);
        bookingRepository.createBooking(booking);
    }

    @Override
    public Map<BookingStatus, List<BookingWithClient>> getBookingsWithClientByProviderId(Long providerId){
        List<BookingWithClient> bookingWithClients = bookingRepository.getBookingsWithClientByProviderId(providerId);
        return bookingWithClients.stream()
                .collect(Collectors.groupingBy(
                        BookingWithClient::getStatus,
                        Collectors.toList()
                ));
    }

    @Override
    public Map<BookingStatus, List<BookingWithProvider>> getBookingsWithProviderByUserId(Long userId){
        List<BookingWithProvider> bookingWithProviders = bookingRepository.getBookingsWithProviderByUserId(userId);
        return bookingWithProviders.stream()
                .collect(Collectors.groupingBy(
                        BookingWithProvider::getStatus,
                        Collectors.toList()
                ));
    }

    @Override
    public Booking getBookingById(Long id) {
        Booking booking;
        try {
            booking = bookingRepository.getBookingById(id);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(e);
        }
        return booking;
    }

    @Override
    public BookingWithProvider getBookingWithProviderById(Long id) {
        return bookingRepository.getBookingWithProviderById(id);
    }

    @Override
    public void changeBookingStatusById(Long bookingId, BookingStatus status) {
        bookingRepository.updateBookingById(bookingId, status);
    }

    @Override
    public void deleteBookingById(Long bookingId) {
        Booking booking = bookingRepository.getBookingById(bookingId);
        if (booking.getStatus() == BookingStatus.WORKING || booking.getStatus() == BookingStatus.COMPLETED){
            throw new DeleteObjectException("Нельзя удалить услугу с этим статусом");
        }
        bookingRepository.deleteBookingById(bookingId);
    }
}
