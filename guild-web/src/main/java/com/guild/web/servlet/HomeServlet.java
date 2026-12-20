package com.guild.web.servlet;

import com.guild.core.model.Guild;
import com.guild.core.model.Hero;
import com.guild.core.model.Quest;
import com.guild.core.service.GuildService;
import com.guild.web.GuildContextListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        GuildService service = (GuildService) getServletContext()
                .getAttribute(GuildContextListener.GUILD_SERVICE_ATTRIBUTE);

        List<Guild> guilds = service.getAllGuilds();
        List<Hero> heroes = service.getAllHeroes();
        List<Quest> quests = service.getAllQuests();

        req.setAttribute("guilds", guilds);
        req.setAttribute("heroes", heroes);
        req.setAttribute("quests", quests);
        req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
    }
}
