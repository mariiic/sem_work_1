package org.example.repositories.users.user;

import org.example.models.users.User;

public interface UserRepository {
    Long createUser(User user);
    User getUserByLogin(String login);
    User getUserById(Long id);
    void updateUserById(User user);
    void updateIsProviderById(Long userId, Boolean isProvider);
    void deleteUserById(Long id);
    Boolean isLoginExist(String Login);
}
