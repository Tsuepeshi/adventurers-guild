package com.guild.web.servlet;

import com.guild.core.model.User;
import com.guild.core.model.UserRole;
import com.guild.core.service.GuildService;
import com.guild.web.GuildContextListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet({"/quests/take-quest", "/cabinet/take-quest"})
public class TakeQuestServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (user.getRole() != UserRole.ADVENTURER || user.getHeroId() == null) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Взять квест может только искатель с привязанным героем");
            return;
        }

        GuildService service = (GuildService) getServletContext()
                .getAttribute(GuildContextListener.GUILD_SERVICE_ATTRIBUTE);

        String questIdParam = req.getParameter("questId");
        try {
            long questId = Long.parseLong(questIdParam);
            service.assignQuest(user.getHeroId(), questId);
            session.setAttribute("questFlashSuccess", "Квест взят: контракт заключён.");
        } catch (NumberFormatException e) {
            session.setAttribute("questFlashError", "Некорректный идентификатор квеста.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            session.setAttribute("questFlashError", e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/quests");
    }
}
