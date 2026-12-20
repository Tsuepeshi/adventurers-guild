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
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/guilds")
public class GuildServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        GuildService service = (GuildService) getServletContext()
                .getAttribute(GuildContextListener.GUILD_SERVICE_ATTRIBUTE);

        List<Guild> guilds = service.getAllGuilds();
        Map<Long, Long> heroCounts = service.getAllHeroes().stream()
                .filter(h -> h.getGuildId() != null)
                .collect(Collectors.groupingBy(Hero::getGuildId, Collectors.counting()));
        Map<Long, Long> questCounts = service.getAllQuests().stream()
                .filter(q -> q.getGuildId() != null)
                .collect(Collectors.groupingBy(Quest::getGuildId, Collectors.counting()));

        req.setAttribute("guilds", guilds);
        req.setAttribute("heroCounts", heroCounts);
        req.setAttribute("questCounts", questCounts);
        req.getRequestDispatcher("/WEB-INF/views/guilds.jsp").forward(req, resp);
    }
}
