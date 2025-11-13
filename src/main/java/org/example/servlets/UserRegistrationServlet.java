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
import org.example.services.interfaces.AuthService;

import java.io.IOException;

@WebServlet("/registration/user")
public class UserRegistrationServlet extends HttpServlet {
    private AuthService authService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.authService = (AuthService) config.getServletContext().getAttribute("authService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/userRegistration.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String login = String.valueOf(req.getParameter("login"));
        String password = String.valueOf(req.getParameter("password"));
        String passwordRepeat = String.valueOf(req.getParameter("passwordRepeat"));
        String telegram = String.valueOf(req.getParameter("telegram"));
        String phoneNumber = String.valueOf(req.getParameter("phoneNumber"));

        String sessionId;
        try {
            sessionId = authService.registerPlainUser(login, password, passwordRepeat, telegram, phoneNumber);
        } catch (FormValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/userRegistration.jsp").forward(req, resp);
            return;
        }
        Cookie cookie = new Cookie("sessionId", sessionId);
        cookie.setMaxAge(60 * 60);
        resp.addCookie(cookie);
        resp.sendRedirect(req.getContextPath() + "/");
    }
}

