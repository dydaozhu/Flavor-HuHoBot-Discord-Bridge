package com.flavor.huhobot;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LanguageFilesTest {

    private static final String[] LOCALES = {"zh_CN", "en_US", "ja_JP", "ru_RU"};

    @Test
    void allLanguagesHaveTheSameKeys() throws Exception {
        YamlConfiguration base = load("en_US");
        Set<String> expected = new TreeSet<>(base.getKeys(true));
        for (String locale : LOCALES) {
            YamlConfiguration yaml = load(locale);
            assertEquals(5, yaml.getInt("language-version"), locale);
            assertEquals(expected, new TreeSet<>(yaml.getKeys(true)), locale);
            assertTrue(yaml.getString("prefix", "").contains("HuHoBot"), locale);
        }
    }

    private YamlConfiguration load(String locale) throws Exception {
        try (InputStream stream = getClass().getClassLoader()
                .getResourceAsStream("lang/" + locale + ".yml")) {
            assertNotNull(stream, locale);
            return YamlConfiguration.loadConfiguration(
                    new InputStreamReader(stream, StandardCharsets.UTF_8));
        }
    }
}

