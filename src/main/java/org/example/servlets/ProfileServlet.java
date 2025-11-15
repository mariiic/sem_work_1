package org.example.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.helpers.dto.BookingWithClient;
import org.example.helpers.dto.BookingWithProvider;
import org.example.helpers.dto.ReviewDTO;
import org.example.helpers.enums.BookingStatus;
import org.example.models.users.Provider;
import org.example.models.users.User;
import org.example.services.interfaces.*;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private BookingService bookingService;
    private ReviewService reviewService;
    private RatingService ratingService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.bookingService = (BookingService) config.getServletContext().getAttribute("bookingService");
        this.reviewService = (ReviewService) config.getServletContext().getAttribute("reviewService");
        this.ratingService = (RatingService) config.getServletContext().getAttribute("ratingService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getAttribute("user");
        Long userId = currentUser.getId();
        List<ReviewDTO> reviewsOnClient = reviewService.getReviewsOnClientById(userId);
        Map<BookingStatus, List<BookingWithProvider>> bookingStatusListMap = bookingService.getBookingsWithProviderByUserId(userId);

        req.setAttribute("user", currentUser);
        req.setAttribute("reviewsOnClient", reviewsOnClient);
        req.setAttribute("requestBookingsAsClient",
                bookingStatusListMap.getOrDefault(BookingStatus.REQUEST, Collections.emptyList()));
        req.setAttribute("rejectedBookingsAsClient",
                bookingStatusListMap.getOrDefault(BookingStatus.REJECTED, Collections.emptyList()));
        req.setAttribute("workingBookingsAsClient",
                bookingStatusListMap.getOrDefault(BookingStatus.WORKING, Collections.emptyList()));
        req.setAttribute("completedBookingsAsClient",
                bookingStatusListMap.getOrDefault(BookingStatus.COMPLETED, Collections.emptyList()));

        if (currentUser.isServiceProvider()){
            Provider provider = currentUser.getProviderProfile();
            List<ReviewDTO> reviewsOnProvider = reviewService.getReviewsOnProviderById(userId);
            Map<BookingStatus, List<BookingWithClient>> bookingsWithClient = bookingService.getBookingsWithClientByProviderId(userId);
            Double averageRating = ratingService.getAverageRatingByProviderId(userId);

            req.setAttribute("provider", provider);
            req.setAttribute("averageRating", averageRating);
            req.setAttribute("reviewsOnProvider", reviewsOnProvider);
            req.setAttribute("requestBookingsAsProvider",
                    bookingsWithClient.getOrDefault(BookingStatus.REQUEST, Collections.emptyList()));
            req.setAttribute("workingBookingsAsProvider",
                    bookingsWithClient.getOrDefault(BookingStatus.WORKING, Collections.emptyList()));
            req.setAttribute("completedBookingsAsProvider",
                    bookingsWithClient.getOrDefault(BookingStatus.COMPLETED, Collections.emptyList()));
            req.getRequestDispatcher("/WEB-INF/views/providerProfile.jsp").forward(req, resp);
        } else {
            req.getRequestDispatcher("/WEB-INF/views/userProfile.jsp").forward(req, resp);
        }
    }
}
