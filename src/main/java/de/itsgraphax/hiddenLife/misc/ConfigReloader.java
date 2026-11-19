package de.itsgraphax.hiddenLife.misc;

import org.bukkit.Bukkit;
import org.bukkit.Difficulty;

import java.util.ArrayList;
import java.util.List;

import static de.itsgraphax.hiddenLife.HiddenLife.hlp;

public final class ConfigReloader {
    private static void verify() {
        var config = hlp.getConfig();

        List<String> colors = new ArrayList<>(config.getStringList("lives.colors"));
        int amount = config.getInt("lives.amount") + 1;
        if (colors.size() != amount) {
            hlp.logger.error("The amount of colors does not correspond to the amount of lives! The plugin will insert filler colors for you if there aren't enough. (The first entry is for spectators)");
            while (colors.size() < amount) colors.add("#404040");
            config.set("lives.colors", colors);
        }
    }

    private static void execChanges() {
        var config = hlp.getConfig();

        if (config.getBoolean("forceRules.difficultyHard"))
            Bukkit.getWorlds().forEach(w -> w.setDifficulty(Difficulty.HARD));
    }

    public static void reload() {
        var config = hlp.getConfig();
        config.options().copyDefaults(true);
        hlp.saveDefaultConfig();
        hlp.reloadConfig();

        verify();
        execChanges();
    }
}
