package org.example.services.impl;

import org.example.exeptions.DeleteObjectException;
import org.example.exeptions.FormValidationException;
import org.example.helpers.dto.BookingWithClient;
import org.example.helpers.enums.BookingStatus;
import org.example.models.ServiceType;
import org.example.models.users.Provider;
import org.example.repositories.bookings.BookingRepository;
import org.example.repositories.users.UserRepositoryFacade;
import org.example.services.interfaces.ProviderProfileService;

import java.util.List;
import java.util.stream.Collectors;

public class ProviderProfileServiceImpl implements ProviderProfileService {
    private final UserRepositoryFacade userRepository;
    private final BookingRepository bookingRepository;

    public ProviderProfileServiceImpl(UserRepositoryFacade userRepository, BookingRepository bookingRepository) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    public void editProviderById(Long providerId, Long serviceTypeId, String description, Integer minPrice, Integer maxPrice) {
        if (serviceTypeId == null || description == null){
            throw new FormValidationException("Все поля должны быть заполнены");
        }
        if (minPrice == null || maxPrice == null){
            throw new FormValidationException("Все поля должны быть заполнены. Если сомневаетесь в цене, поставьте приблизительную и укажите в описании профиля более подробную информацию");
        }
        if (minPrice > maxPrice){
            throw new FormValidationException("Минимальная цена не может быть больше максимальной");
        }
        Provider provider = new Provider(providerId,
                serviceTypeId,
                description,
                minPrice,
                maxPrice);
        userRepository.updateProviderById(provider);
    }

    @Override
    public void deleteProviderById(Long providerId) {
        List<BookingWithClient> requestBookings = bookingRepository.getBookingsWithClientByProviderId(providerId).stream().filter(bookingWithClient -> bookingWithClient.getStatus() == BookingStatus.REQUEST).collect(Collectors.toList());
        List<BookingWithClient> workingBookings = bookingRepository.getBookingsWithClientByProviderId(providerId).stream().filter(bookingWithClient -> bookingWithClient.getStatus() == BookingStatus.WORKING).collect(Collectors.toList());
        if (!workingBookings.isEmpty()){
            throw new DeleteObjectException("Вы не можете удалить профиль, пока у вас есть активные заказы");
        }
        if (!requestBookings.isEmpty()){
            throw new DeleteObjectException("Вы не можете удалить профиль, пока у вас есть запросы от клиентов");
        }
        userRepository.deleteProviderById(providerId);
    }
}
