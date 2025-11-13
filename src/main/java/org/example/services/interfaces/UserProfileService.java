package org.example.services.interfaces;

public interface UserProfileService {
    void editUserById(Long userId, String login, String password, String passwordRepeat, String telegram, String phoneNumber);
    void createProviderOnExistingUser(Long userId, Long serviceTypeId, String description, Integer minPrice, Integer maxPrice);
}
