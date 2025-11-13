package org.example.services.impl;

import org.example.exeptions.AuthenticationException;
import org.example.exeptions.FormValidationException;
import org.example.helpers.PasswordEncoder;
import org.example.models.Session;
import org.example.models.users.Provider;
import org.example.models.users.User;
import org.example.repositories.session.SessionRepository;
import org.example.repositories.users.UserRepositoryFacade;
import org.example.services.interfaces.AuthService;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Properties;
import java.util.UUID;

public class AuthServiceImpl implements AuthService {
    private final SessionRepository sessionRepository;
    private final UserRepositoryFacade userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Duration sessionDuration;

    public AuthServiceImpl(SessionRepository sessionRepository, UserRepositoryFacade userRepository, PasswordEncoder passwordEncoder) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionDuration = getSessionDuration();
    }

    private Duration getSessionDuration(){
        Duration duration;
        Properties properties = new Properties();
        InputStream inputStream = getClass().getResourceAsStream("/application.properties");
        try {
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        int durationFromProperty = Integer.parseInt(properties.getProperty("sessionDuration"));
        duration = Duration.ofMinutes(durationFromProperty);
        return duration;
    }

    @Override
    public String registerPlainUser(String login, String password, String passwordRepeat, String telegram, String phoneNumber) {
        if (login == null || password == null || passwordRepeat == null || telegram == null || phoneNumber == null ){
            throw new FormValidationException("Все поля должны быть заполнены");
        }
        if (!password.equals(passwordRepeat)){
            throw new FormValidationException("Введенные пароли не совпадают");
        }
        if (!isCorrectPhoneNumber(phoneNumber)){
            throw new FormValidationException("Введенный номер телефона не корректен");
        }
        if (userRepository.isLoginExist(login)){
            throw new FormValidationException("Пользователь с таким логином уже существует");
        }
        String salt = passwordEncoder.getRandomSalt();
        String passwordHash = passwordEncoder.getSaltedPasswordHash(password, salt);
        User user = new User(null, login, passwordHash, salt, telegram, phoneNumber, false, null);
        Long userId = userRepository.createUser(user);
        String sessionId = UUID.randomUUID().toString();
        sessionRepository.addSession(sessionId, userId, LocalDateTime.now().plus(sessionDuration));
        return sessionId;
    }

    private Boolean isCorrectPhoneNumber(String phoneNumber){
        return phoneNumber.startsWith("+7") && phoneNumber.length() == 12
                || phoneNumber.startsWith("8") && phoneNumber.length() == 11;
    }

    @Override
    public String registerProviderUser(String login, String password, String passwordRepeat, String telegram, String phoneNumber, Long serviceTypeId, String description, Integer minPrice, Integer maxPrice) {
        if (login == null || password == null || passwordRepeat == null || telegram == null || phoneNumber == null || serviceTypeId == null || description == null){
            throw new FormValidationException("Все поля должны быть заполнены");
        }
        if (minPrice == null || maxPrice == null){
            throw new FormValidationException("Все поля должны быть заполнены. Если сомневаетесь в цене, поставьте приблизительную и укажите в описании профиля более подробную информацию");
        }
        if (!password.equals(passwordRepeat)){
            throw new FormValidationException("Введенные пароли не совпадают");
        }
        if (!isCorrectPhoneNumber(phoneNumber)){
            throw new FormValidationException("Введенный номер телефона не корректен");
        }
        if (userRepository.isLoginExist(login)){
            throw new FormValidationException("Пользователь с таким логином уже существует");
        }
        if (minPrice > maxPrice){
            throw new FormValidationException("Минимальная цена не может быть больше максимальной");
        }
        String salt = passwordEncoder.getRandomSalt();
        String passwordHash = passwordEncoder.getSaltedPasswordHash(password, salt);
        User user = new User(null, login, passwordHash, salt, telegram, phoneNumber, true, null);
        Long userId = userRepository.createUser(user);
        Provider provider = new Provider(userId,
                serviceTypeId,
                description,
                minPrice,
                maxPrice);
        userRepository.saveProviderOnExistingUser(provider);
        String sessionId = UUID.randomUUID().toString();
        sessionRepository.addSession(sessionId, userId, LocalDateTime.now().plus(sessionDuration));
        return sessionId;
    }

    @Override
    public String loginUser(String login, String password) {
        User user;
        try {
            user = userRepository.getUserByLogin(login);
        } catch (IllegalArgumentException e){
            throw new AuthenticationException(e.getMessage());
        }
        String saltedPasswordHash = passwordEncoder.getSaltedPasswordHash(password, user.getSalt());
        if (!saltedPasswordHash.equals(user.getPasswordHash())){
            throw new AuthenticationException("Неверный пароль");
        }
        String sessionId = UUID.randomUUID().toString();
        sessionRepository.addSession(sessionId, user.getId(), LocalDateTime.now().plus(sessionDuration));
        return sessionId;
    }

    @Override
    public User getUserBySessionId(String sessionId) {
        Session session;
        try {
            session = sessionRepository.getSessionById(sessionId);
        } catch (IllegalArgumentException e) {
            throw new AuthenticationException(e.getMessage());
        }
        if (session.getExpireAt().isBefore(LocalDateTime.now())) {
            throw new AuthenticationException("Сессия завершена");
        }
        return userRepository.getUserById(session.getUserId());
    }
}
