package org.example.services.interfaces;

public interface ProviderProfileService {
    void editProviderById(Long providerId, Long serviceTypeId, String description, Integer minPrice, Integer maxPrice);
    void deleteProviderById(Long providerId);
}
