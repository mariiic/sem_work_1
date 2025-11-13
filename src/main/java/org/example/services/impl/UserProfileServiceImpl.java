package org.example.services.impl;

import org.example.exeptions.FormValidationException;
import org.example.helpers.PasswordEncoder;
import org.example.models.users.Provider;
import org.example.models.users.User;
import org.example.repositories.users.UserRepositoryFacade;
import org.example.services.interfaces.UserProfileService;


public class UserProfileServiceImpl implements UserProfileService {
    private final UserRepositoryFacade userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserProfileServiceImpl(UserRepositoryFacade userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void editUserById(Long userId, String login, String password, String passwordRepeat, String telegram, String phoneNumber) {
        User prevUser = userRepository.getUserById(userId);
        if (login == null || password == null || passwordRepeat == null || telegram == null || phoneNumber == null ){
            throw new FormValidationException("Все поля должны быть заполнены");
        }
        if (!password.equals(passwordRepeat)){
            throw new FormValidationException("Пароли не совпадают");
        }
        if (!isCorrectPhoneNumber(phoneNumber)){
            throw new FormValidationException("Некорректный номер телефона");
        }
        if (userRepository.isLoginExist(login) && !login.equals(prevUser.getLogin())){
            throw new FormValidationException("Пользователь с таким логином уже существует");
        }
        String salt = passwordEncoder.getRandomSalt();
        String newPasswordHash = passwordEncoder.getSaltedPasswordHash(password, salt);
        User user = new User(userId, login, newPasswordHash, salt, telegram, phoneNumber, prevUser.isServiceProvider(), prevUser.getProviderProfile());
        userRepository.updateUserById(user);
    }

    @Override
    public void createProviderOnExistingUser(Long userId, Long serviceTypeId, String description, Integer minPrice, Integer maxPrice) {
        if (serviceTypeId == null || description == null){
            throw new FormValidationException("Все поля должны быть заполнены");
        }
        if (minPrice == null || maxPrice == null){
            throw new FormValidationException("Все поля должны быть заполнены. Если сомневаетесь в цене, поставьте приблизительную и укажите в описании профиля более подробную информацию");
        }
        if (minPrice > maxPrice){
            throw new FormValidationException("Минимальная цена не может быть больше максимальной");
        }
        Provider provider = new Provider(userId,
                serviceTypeId,
                description,
                minPrice,
                maxPrice);
        userRepository.saveProviderOnExistingUser(provider);
    }

    private Boolean isCorrectPhoneNumber(String phoneNumber){
        return phoneNumber.startsWith("+7") && phoneNumber.length() == 12
                || phoneNumber.startsWith("8") && phoneNumber.length() == 11;
    }
}
