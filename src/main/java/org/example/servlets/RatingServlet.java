package org.example.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.exeptions.AccessException;
import org.example.exeptions.RatingCreationException;
import org.example.models.Booking;
import org.example.models.users.User;
import org.example.services.interfaces.BookingService;
import org.example.services.interfaces.RatingService;

import java.io.IOException;

@WebServlet("/createRating")
public class RatingServlet extends HttpServlet {
    private RatingService ratingService;
    private BookingService bookingService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.ratingService = (RatingService) config.getServletContext().getAttribute("ratingService");
        this.bookingService = (BookingService) config.getServletContext().getAttribute("bookingService");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getAttribute("user");
        Long bookingId = Long.valueOf(req.getParameter("bookingId"));
        Integer rating = Integer.valueOf(req.getParameter("rating"));
        Booking booking = bookingService.getBookingById(bookingId);
        if (!booking.getClientId().equals(currentUser.getId())){
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Невозможно удалить профиль");
            return;
        }
        try {
            ratingService.addRating(bookingId, rating);
            resp.sendRedirect("/profile");
        } catch (RatingCreationException | AccessException e){
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/createRating.jsp").forward(req, resp);
            return;
        }
    }
}
