package org.example.servlets;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.exeptions.DeleteObjectException;
import org.example.exeptions.FormValidationException;
import org.example.models.users.Provider;
import org.example.models.users.User;
import org.example.services.interfaces.*;

import java.io.IOException;

@WebServlet("/editProfile")
public class EditProfileServlet extends HttpServlet {
    private ProviderProfileService providerProfileService;
    private UserProfileService userProfileService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.providerProfileService = (ProviderProfileService) config.getServletContext().getAttribute("providerProfileService");
        this.userProfileService = (UserProfileService) config.getServletContext().getAttribute("userProfileService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getAttribute("user");
        if (currentUser.isServiceProvider()){
            Provider currentProvider = currentUser.getProviderProfile();
            req.setAttribute("currentProvider", currentProvider);
        }
        req.getRequestDispatcher("/WEB-INF/editProfile.jsp").forward(req, resp);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getAttribute("user");
        StringBuilder jsonBuilder = new StringBuilder();
        String line;
        while ((line = req.getReader().readLine()) != null) {
            jsonBuilder.append(line);
        }
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode jsonNode = objectMapper.readTree(jsonBuilder.toString());
        long userId = jsonNode.get("userId").asLong();
        String login = jsonNode.get("login").asText();
        String password = jsonNode.get("password").asText();
        String passwordRepeat = jsonNode.get("passwordRepeat").asText();
        String telegram = jsonNode.get("telegram").asText();
        String phoneNumber = jsonNode.get("phoneNumber").asText();
        if (currentUser.isServiceProvider()){
            long serviceTypeId = jsonNode.get("serviceTypeId").asLong();
            String description = jsonNode.get("description").asText();
            Integer minPrice = Integer.valueOf(jsonNode.get("minPrice").asText());
            Integer maxPrice = Integer.valueOf(jsonNode.get("maxPrice").asText());
            try {
                userProfileService.editUserById(userId, login, password, passwordRepeat, telegram, phoneNumber);
                providerProfileService.editProviderById(userId, serviceTypeId, description, minPrice, maxPrice);
            } catch (FormValidationException e) {
                req.setAttribute("error", e.getMessage());
                req.getRequestDispatcher("/WEB-INF/views/editProfile.jsp").forward(req, resp);
                return;
            }
        } else {
            try {
                userProfileService.editUserById(userId, login, password, passwordRepeat, telegram, phoneNumber);
            } catch (FormValidationException e) {
                req.setAttribute("error", e.getMessage());
                req.getRequestDispatcher("/WEB-INF/views/editProfile.jsp").forward(req, resp);
                return;
            }
        }
        resp.sendRedirect(req.getContextPath() + "/profile");
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getAttribute("user");
        if (!currentUser.isServiceProvider()){
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Невозможно удалить профиль");
            return;
        }
        try {
            providerProfileService.deleteProviderById(currentUser.getId());
        } catch (DeleteObjectException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, resp);
            return;
        }
    }
}
