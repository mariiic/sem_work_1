package org.example.listeners;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.example.helpers.PaginationUtil;
import org.example.helpers.PasswordEncoder;
import org.example.repositories.ServiceTypeRepository;
import org.example.repositories.ServiceTypeRepositoryImpl;
import org.example.repositories.bookings.BookingRepository;
import org.example.repositories.bookings.BookingRepositoryImpl;
import org.example.repositories.ratings.RatingRepository;
import org.example.repositories.ratings.RatingRepositoryImpl;
import org.example.repositories.reviews.ReviewRepository;
import org.example.repositories.reviews.ReviewRepositoryImpl;
import org.example.repositories.session.SessionRepository;
import org.example.repositories.session.SessionRepositoryImpl;
import org.example.repositories.users.UserRepositoryFacade;
import org.example.repositories.users.provider.ProviderRepository;
import org.example.repositories.users.provider.ProviderRepositoryImpl;
import org.example.repositories.users.user.UserRepository;
import org.example.repositories.users.user.UserRepositoryImpl;
import org.example.services.impl.*;
import org.example.services.interfaces.*;

@WebListener
public class InitListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        UserRepository userRepository = new UserRepositoryImpl();
        ServiceTypeRepository serviceTypeRepository = new ServiceTypeRepositoryImpl();
        ProviderRepository providerRepository = new ProviderRepositoryImpl();
        UserRepositoryFacade userRepositoryFacade = new UserRepositoryFacade(userRepository, providerRepository);

        SessionRepository sessionRepository = new SessionRepositoryImpl();
        BookingRepository bookingRepository = new BookingRepositoryImpl();
        RatingRepository ratingRepository = new RatingRepositoryImpl();
        ReviewRepository reviewRepository = new ReviewRepositoryImpl();
        PasswordEncoder passwordEncoder = new PasswordEncoder();
        PaginationUtil paginationUtil = new PaginationUtil();

        // Инициализация сервисов
        AuthService authService = new AuthServiceImpl(sessionRepository, userRepositoryFacade, passwordEncoder);
        UserProfileService userProfileService = new UserProfileServiceImpl(userRepositoryFacade, passwordEncoder);
        ProviderProfileService providerProfileService = new ProviderProfileServiceImpl(userRepositoryFacade, bookingRepository);
        BookingService bookingService = new BookingServiceImpl(bookingRepository);
        RatingService ratingService = new RatingServiceImpl(ratingRepository, bookingRepository);
        ReviewService reviewService = new ReviewServiceImpl(reviewRepository, bookingRepository);
        ServiceTypeService serviceTypeService = new ServiceTypeServiceImpl(serviceTypeRepository);
        UserCatalogService userCatalogService = new UserCatalogServiceImpl(userRepositoryFacade, paginationUtil);

        // Установка сервисов в контекст приложения
        sce.getServletContext().setAttribute("authService", authService);
        sce.getServletContext().setAttribute("userProfileService", userProfileService);
        sce.getServletContext().setAttribute("providerProfileService", providerProfileService);
        sce.getServletContext().setAttribute("bookingService", bookingService);
        sce.getServletContext().setAttribute("ratingService", ratingService);
        sce.getServletContext().setAttribute("reviewService", reviewService);
        sce.getServletContext().setAttribute("serviceTypeService", serviceTypeService);
        sce.getServletContext().setAttribute("userCatalogService", userCatalogService);
    }
}
