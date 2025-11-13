package org.example.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.exeptions.FormValidationException;
import org.example.helpers.dto.BookingWithProvider;
import org.example.models.users.User;
import org.example.services.interfaces.BookingService;

import java.io.IOException;

@WebServlet("/booking")
public class BookingServlet extends HttpServlet {
    private BookingService bookingService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.bookingService = (BookingService) config.getServletContext().getAttribute("bookingService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getAttribute("user");
        Long bookingId = Long.parseLong(req.getParameter("id"));;
        BookingWithProvider booking = bookingService.getBookingWithProviderById(bookingId);
        if (!currentUser.getId().equals(booking.getClientId())){
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Доступ запрещен");
            return;
        }
        req.setAttribute("booking", booking);
        req.getRequestDispatcher("/WEB-INF/views/bookingInfo.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getAttribute("user");
        Long clientId = currentUser.getId();
        Long providerId = Long.valueOf(req.getParameter("providerId"));
        String title = req.getParameter("title");
        String description = req.getParameter("description");
        try {
            bookingService.createBooking(clientId, providerId, title, description);
        } catch (FormValidationException e) {
            req.setAttribute("error", e.getMessage());
            return;
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"status\": \"error\", \"message\": \"Ошибка при создании заказа\"}");
        }
    }
}
