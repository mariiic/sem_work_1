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
import org.example.services.interfaces.UserProfileService;

import java.io.IOException;

@WebServlet("/create-provider")
public class CreateProviderServlet extends HttpServlet {
    private UserProfileService userProfileService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.userProfileService = (UserProfileService) config.getServletContext().getAttribute("userProfileService");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long userId = Long.valueOf(req.getParameter("userId"));
        Long serviceTypeId = Long.valueOf(req.getParameter("serviceTypeId"));
        String description = String.valueOf(req.getParameter("description"));
        Integer minPrice = Integer.valueOf(req.getParameter("minPrice"));
        Integer maxPrice = Integer.valueOf(req.getParameter("maxPrice"));
        try {
            userProfileService.createProviderOnExistingUser(userId, serviceTypeId, description, minPrice, maxPrice);
        } catch (FormValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/userProfile.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/profile");
    }
}
