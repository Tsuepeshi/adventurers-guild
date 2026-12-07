package com.guild.cli.command;

import com.guild.core.factory.ApplicationFactory;
import com.guild.core.service.GuildService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandFactoryTest {

    @Test
    void registersAllExpectedCommandsIncludingPromotion() {
        GuildService service = ApplicationFactory.createGuildService(ApplicationFactory.StorageType.IN_MEMORY);
        CommandFactory factory = new CommandFactory(service);

        assertEquals(8, factory.getAllCommands().size());
        assertTrue(factory.getCommand("1").isPresent());
        assertTrue(factory.getCommand("3").isPresent());
        assertInstanceOf(PromoteHeroCommand.class, factory.getCommand("3").orElseThrow());
        assertInstanceOf(BrowseGuildCommand.class, factory.getCommand("8").orElseThrow());
        assertTrue(factory.getCommand("99").isEmpty());
    }
}
