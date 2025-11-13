package org.example.services.interfaces;

import org.example.models.users.User;

public interface AuthService {
    String registerPlainUser(String login, String password, String passwordRepeat, String telegram, String phoneNumber);
    String registerProviderUser(String login, String password, String passwordRepeat, String telegram, String phoneNumber, Long serviceTypeId, String description, Integer minPrice, Integer maxPrice);
    String loginUser(String login, String password);
    User getUserBySessionId(String sessionId);
}
