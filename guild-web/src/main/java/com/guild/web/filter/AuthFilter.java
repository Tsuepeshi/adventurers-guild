package com.guild.web.filter;

import com.guild.core.model.User;
import com.guild.core.model.UserRole;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(urlPatterns = {"/admin", "/admin/*", "/cabinet", "/cabinet/*", "/quests/take-quest"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (path.equals("/admin") || path.startsWith("/admin/")) {
            if (user.getRole() != UserRole.WORKER) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Доступ только для работника гильдии");
                return;
            }
        }

        if (path.equals("/cabinet") || path.startsWith("/cabinet/")
                || path.equals("/quests/take-quest")) {
            if (user.getRole() != UserRole.ADVENTURER) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Доступ только для искателя приключений");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
