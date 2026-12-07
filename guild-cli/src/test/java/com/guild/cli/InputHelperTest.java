package com.guild.cli;

import com.guild.core.model.HeroClass;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class InputHelperTest {

    @Test
    void retriesInvalidIntUntilValidInputProvided() {
        Scanner scanner = new Scanner(new ByteArrayInputStream("abc\n0\n7\n".getBytes(StandardCharsets.UTF_8)));
        int value = InputHelper.readInt(scanner, "Уровень", 1);
        assertEquals(7, value);
    }

    @Test
    void readsEnumByIndexOrName() {
        Scanner byIndex = new Scanner(new ByteArrayInputStream("2\n".getBytes(StandardCharsets.UTF_8)));
        assertEquals(HeroClass.MAGE, InputHelper.readEnum(byIndex, "Класс", HeroClass.class));

        Scanner byName = new Scanner(new ByteArrayInputStream("rogue\n".getBytes(StandardCharsets.UTF_8)));
        assertEquals(HeroClass.ROGUE, InputHelper.readEnum(byName, "Класс", HeroClass.class));
    }

    @Test
    void throwsCommandCancelledExceptionOnCancelKeyword() {
        Scanner scanner = new Scanner(new ByteArrayInputStream("отмена\n".getBytes(StandardCharsets.UTF_8)));
        assertThrows(InputHelper.CommandCancelledException.class,
                () -> InputHelper.readLong(scanner, "ID героя"));
    }
}
