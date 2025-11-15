package org.example.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.exeptions.DeleteObjectException;
import org.example.exeptions.FormValidationException;
import org.example.helpers.dto.BookingWithProvider;
import org.example.helpers.enums.BookingStatus;
import org.example.models.Booking;
import org.example.models.users.User;
import org.example.services.interfaces.BookingService;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Map;

@WebServlet("/booking")
public class BookingServlet extends HttpServlet {
    private BookingService bookingService;
    private final ObjectMapper objectMapper = new ObjectMapper();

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
            resp.sendRedirect("/");
        } catch (FormValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(req, resp);
            return;
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"status\": \"error\", \"message\": \"Ошибка при создании заказа\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getAttribute("user");
        Long bookingId = Long.parseLong(req.getParameter("id"));
        try {
            BookingWithProvider booking = bookingService.getBookingWithProviderById(bookingId);
            if (!currentUser.getId().equals(booking.getClientId())) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Доступ запрещен");
                return;
            }
            bookingService.deleteBookingById(bookingId);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write("{\"status\": \"success\", \"message\": \"Заявка успешно удалена\"}");
        } catch (DeleteObjectException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}");
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().write("{\"status\": \"error\", \"message\": \"Заявка не найдена\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getAttribute("user");

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            Map<String, Object> requestData = objectMapper.readValue(req.getReader(), Map.class);
            Long bookingId = Long.valueOf(requestData.get("bookingId").toString());
            String statusStr = (String) requestData.get("status");

            BookingStatus status = BookingStatus.valueOf(statusStr);

            Booking booking = bookingService.getBookingById(bookingId);
            if (!currentUser.getId().equals(booking.getProviderId())) {
                resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                resp.getWriter().write("{\"status\": \"error\", \"message\": \"Доступ запрещен\"}");
                return;
            }

            bookingService.changeBookingStatusById(bookingId, status);

            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write("{\"status\": \"success\", \"message\": \"Статус заявки успешно обновлен\"}");

        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"status\": \"error\", \"message\": \"Неверный статус заявки\"}");
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"status\": \"error\", \"message\": \"Ошибка при обновлении заявки\"}");
        }
    }
}
