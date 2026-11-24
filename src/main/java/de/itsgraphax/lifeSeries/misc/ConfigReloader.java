package de.itsgraphax.lifeSeries.misc;

import org.bukkit.Bukkit;
import org.bukkit.Difficulty;

import java.util.ArrayList;
import java.util.List;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

public final class ConfigReloader {
    private static void verify() {
        var config = lsp.getConfig();

        List<String> colors = new ArrayList<>(config.getStringList("lives.colors"));
        int amount = config.getInt("lives.default") + 1;
        if (colors.size() < amount) {
            lsp.logger.error("The amount of colors does not correspond to the amount of lives! The plugin will insert filler colors for you if there aren't enough. (The first entry is for spectators)");
            while (colors.size() < amount) colors.add("#404040");
            config.set("lives.colors", colors);
        }
    }

    private static void execChanges() {
        var config = lsp.getConfig();

        lsp.rt.reloadConfig();

        String difficulty = config.getString("rules.difficulty");
        if (difficulty != null) Bukkit.getWorlds().forEach(w -> w.setDifficulty(Difficulty.valueOf(difficulty)));

        double worldborder = config.getDouble("rules.worldborder");
        if (worldborder > 0) Bukkit.getWorlds().forEach(w -> w.getWorldBorder().setSize(worldborder));
    }

    public static void reload() {
        var config = lsp.getConfig();
        config.options().copyDefaults(true);
        lsp.saveDefaultConfig();
        lsp.reloadConfig();

        verify();
        execChanges();
    }
}
