package com.guild.web;

import com.guild.core.factory.ApplicationFactory;
import com.guild.core.service.GuildService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class GuildContextListener implements ServletContextListener {

    public static final String GUILD_SERVICE_ATTRIBUTE = "guildService";

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        GuildService guildService = ApplicationFactory.createGuildService(ApplicationFactory.StorageType.POSTGRESQL);
        context.setAttribute(GUILD_SERVICE_ATTRIBUTE, guildService);
        context.log("GuildService initialized with PostgreSQL storage");
    }
}
