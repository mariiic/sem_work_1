package org.example.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.exeptions.BookingCreationException;
import org.example.exeptions.ReviewCreationException;
import org.example.helpers.enums.ReviewAuthorType;
import org.example.models.users.User;
import org.example.services.interfaces.ReviewService;

import java.io.IOException;

@WebServlet("/createReview")
public class ReviewServlet extends HttpServlet {
    private ReviewService reviewService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.reviewService = (ReviewService) config.getServletContext().getAttribute("reviewService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/createReview.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getAttribute("user");
        Long targetUserId = Long.valueOf(req.getParameter("targetUserId"));
        String reviewText = req.getParameter("reviewText");
        ReviewAuthorType reviewAuthorType = ReviewAuthorType.valueOf(req.getParameter("reviewAuthorType"));
        try{
            if (reviewAuthorType == ReviewAuthorType.CLIENT){
                reviewService.createReviewOnProvider(currentUser.getId(), targetUserId, reviewText);
                resp.sendRedirect("/profile");
            } else if (reviewAuthorType == ReviewAuthorType.PROVIDER) {
                reviewService.createReviewOnClient(currentUser.getId(), targetUserId, reviewText);
                resp.sendRedirect("/profile");
            }
        } catch (ReviewCreationException e){
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/createReview.jsp").forward(req, resp);
            return;
        }
    }
}
