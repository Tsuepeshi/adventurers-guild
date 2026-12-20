package com.guild.web.servlet;

import com.guild.core.service.GuildService;
import com.guild.web.GuildContextListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        GuildService service = (GuildService) getServletContext()
                .getAttribute(GuildContextListener.GUILD_SERVICE_ATTRIBUTE);
        req.setAttribute("guildCount", service.getAllGuilds().size());
        req.setAttribute("heroCount", service.getAllHeroes().size());
        req.setAttribute("questCount", service.getAllQuests().size());
        req.getRequestDispatcher("/WEB-INF/views/admin/home.jsp").forward(req, resp);
    }
}
