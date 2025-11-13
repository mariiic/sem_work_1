package org.example.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.exeptions.AuthenticationException;
import org.example.models.users.User;
import org.example.services.interfaces.AuthService;

import java.io.IOException;

public class AuthenticationFilter extends HttpFilter {
    private AuthService authService;

    @Override
    public void init(FilterConfig config) throws ServletException {
        this.authService = (AuthService) config.getServletContext().getAttribute("authService");
    }

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        String sessionId = extractSessionId(req.getCookies());
        User user = null;
        if (sessionId != null){
            try {
                user = authService.getUserBySessionId(sessionId);
            } catch (AuthenticationException e) {
                user = null;
            }
        }
        req.setAttribute("user", user);
        chain.doFilter(req, res);
    }

    private String extractSessionId(Cookie[] cookies) {
        try{
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("sessionId")) {
                    return cookie.getValue();
                }
            }
            return null;
        } catch (NullPointerException e){
            return null;
        }
    }
}
