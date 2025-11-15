package org.example.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.helpers.dto.ProviderDTO;
import org.example.helpers.dto.ReviewDTO;
import org.example.models.users.User;
import org.example.services.interfaces.RatingService;
import org.example.services.interfaces.ReviewService;
import org.example.services.interfaces.UserCatalogService;

import java.io.IOException;
import java.util.List;

@WebServlet("/user")
public class UserInfoServlet extends HttpServlet {
    private ReviewService reviewService;
    private UserCatalogService userCatalogService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.reviewService = (ReviewService) config.getServletContext().getAttribute("reviewService");
        this.userCatalogService = (UserCatalogService) config.getServletContext().getAttribute("userCatalogService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long userId = Long.valueOf(req.getParameter("userId"));
        User user = userCatalogService.getUserById(userId);
        List<ReviewDTO> reviews = reviewService.getReviewsOnClientById(userId);
        req.setAttribute("user", user);
        req.setAttribute("reviews", reviews);
        req.getRequestDispatcher("/WEB-INF/views/userInfo.jsp").forward(req, resp);
    }
}
