package org.example.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.helpers.dto.ProviderDTO;
import org.example.helpers.dto.ReviewDTO;
import org.example.services.interfaces.RatingService;
import org.example.services.interfaces.ReviewService;
import org.example.services.interfaces.UserCatalogService;

import java.io.IOException;
import java.util.List;

@WebServlet("/provider")
public class ProviderInfoServlet extends HttpServlet {
    private RatingService ratingService;
    private ReviewService reviewService;
    private UserCatalogService userCatalogService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.ratingService = (RatingService) config.getServletContext().getAttribute("ratingService");
        this.reviewService = (ReviewService) config.getServletContext().getAttribute("reviewService");
        this.userCatalogService = (UserCatalogService) config.getServletContext().getAttribute("userCatalogService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long providerId = Long.valueOf(req.getParameter("providerId"));
        ProviderDTO provider = userCatalogService.getProviderById(providerId);
        List<ReviewDTO> reviews = reviewService.getReviewsOnProviderById(providerId);
        Double averageRating = ratingService.getAverageRatingByProviderId(providerId);
        provider = new ProviderDTO(providerId, provider.getServiceTypeId(),provider.getDescription(), provider.getMinPrice(), provider.getMaxPrice(), provider.getLogin(), provider.getTelegram(), provider.getPhoneNumber(), averageRating);
        req.setAttribute("provider", provider);
        req.setAttribute("reviews", reviews);
        req.setAttribute("averageRating", averageRating);
        req.getRequestDispatcher("/WEB-INF/views/providerInfo.jsp").forward(req, resp);
    }
}
