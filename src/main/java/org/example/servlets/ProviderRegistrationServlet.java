package org.example.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.exeptions.AuthenticationException;
import org.example.exeptions.FormValidationException;
import org.example.models.ServiceType;
import org.example.services.interfaces.AuthService;
import org.example.services.interfaces.ServiceTypeService;

import java.io.IOException;
import java.util.List;

@WebServlet("/registration/provider")
public class ProviderRegistrationServlet extends HttpServlet {
    private AuthService authService;
    private ServiceTypeService serviceTypeService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.authService = (AuthService) config.getServletContext().getAttribute("authService");
        this.serviceTypeService = (ServiceTypeService) config.getServletContext().getAttribute("serviceTypeService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<ServiceType> serviceTypes = serviceTypeService.getAllServiceTypes();
        req.setAttribute("serviceTypes", serviceTypes);
        req.getRequestDispatcher("/WEB-INF/views/providerRegistration.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String login = String.valueOf(req.getParameter("login"));
        String password = String.valueOf(req.getParameter("password"));
        String passwordRepeat = String.valueOf(req.getParameter("passwordRepeat"));
        String telegram = String.valueOf(req.getParameter("telegram"));
        String phoneNumber = String.valueOf(req.getParameter("phoneNumber"));
        Long serviceTypeId = Long.valueOf(req.getParameter("serviceTypeId"));
        String description = String.valueOf(req.getParameter("description"));
        Integer minPrice = Integer.valueOf(req.getParameter("minPrice"));
        Integer maxPrice = Integer.valueOf(req.getParameter("maxPrice"));

        String sessionId;
        try {
            sessionId = authService.registerProviderUser(login, password, passwordRepeat, telegram, phoneNumber, serviceTypeId, description, minPrice, maxPrice);
        } catch (FormValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/providerRegistration.jsp").forward(req, resp);
            return;
        }
        Cookie cookie = new Cookie("sessionId", sessionId);
        cookie.setMaxAge(60 * 60);
        resp.addCookie(cookie);
        resp.sendRedirect(req.getContextPath() + "/");
    }
}
