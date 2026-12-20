package com.guild.web.servlet;

import com.guild.core.model.Hero;
import com.guild.core.model.User;
import com.guild.core.service.GuildService;
import com.guild.web.GuildContextListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/cabinet")
public class CabinetServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("currentUser");

        GuildService service = (GuildService) getServletContext()
                .getAttribute(GuildContextListener.GUILD_SERVICE_ATTRIBUTE);

        Hero hero = null;
        if (user.getHeroId() != null) {
            hero = service.getAllHeroes().stream()
                    .filter(h -> h.getId().equals(user.getHeroId()))
                    .findFirst()
                    .orElse(null);
        }

        req.setAttribute("hero", hero);
        req.getRequestDispatcher("/WEB-INF/views/cabinet/home.jsp").forward(req, resp);
    }
}
