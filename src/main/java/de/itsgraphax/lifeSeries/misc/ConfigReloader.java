package de.itsgraphax.lifeSeries.misc;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

public final class ConfigReloader {
    public static final NamespacedKey ETABLE_RECIPE = NamespacedKey.minecraft("enchanting_table");
    public static final NamespacedKey TNT0_RECIPE = NamespacedKey.minecraft("tnt");
    public static final NamespacedKey TNT2_RECIPE = new NamespacedKey(lsp, "tnt2");
    public static final NamespacedKey TNT4_RECIPE = new NamespacedKey(lsp, "tnt4");
    public static final NamespacedKey COBWEB_RECIPE = new NamespacedKey(lsp, "cobweb");
    public static final NamespacedKey SPAWNER_RECIPE = new NamespacedKey(lsp, "spawner");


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

        if (config.getBoolean("rules.locatorBarOff"))
            Bukkit.getWorlds().forEach(w -> w.setGameRule(GameRules.LOCATOR_BAR, false));
    }


    private static void recipes() {
        if (lsp.getConfig().getBoolean("features.recipes.enchantingTable")) {
            var recipe = new ShapedRecipe(ETABLE_RECIPE, ItemStack.of(Material.ENCHANTING_TABLE));
            recipe.shape(
                    " b ",
                    "dod",
                    "ooo"
            );
            recipe.setIngredient('b', Material.BOOK);
            recipe.setIngredient('d', Material.DIAMOND);
            recipe.setIngredient('o', Material.OBSIDIAN);

            if (!Bukkit.hasRecipe(ETABLE_RECIPE)) Bukkit.addRecipe(recipe);
        }
        else if (Bukkit.hasRecipe(ETABLE_RECIPE)) Bukkit.removeRecipe(ETABLE_RECIPE);

        if (lsp.getConfig().getBoolean("features.recipes.tnt0")) {
            var recipe = new ShapedRecipe(TNT0_RECIPE, ItemStack.of(Material.TNT));
            recipe.shape(
                    "gsg",
                    "sgs",
                    "gsg"
            );
            recipe.setIngredient('s', Material.SAND);
            recipe.setIngredient('g', Material.GUNPOWDER);

            if (!Bukkit.hasRecipe(TNT0_RECIPE)) Bukkit.addRecipe(recipe);
        }
        else if (Bukkit.hasRecipe(TNT0_RECIPE)) Bukkit.removeRecipe(TNT0_RECIPE);

        if (lsp.getConfig().getBoolean("features.recipes.tnt2")) {
            var recipe = new ShapedRecipe(TNT2_RECIPE, ItemStack.of(Material.TNT));
            recipe.shape(
                    "psg",
                    "sgs",
                    "gsp"
            );
            recipe.setIngredient('p', Material.PAPER);
            recipe.setIngredient('s', Material.SAND);
            recipe.setIngredient('g', Material.GUNPOWDER);

            if (!Bukkit.hasRecipe(TNT2_RECIPE)) Bukkit.addRecipe(recipe);
        }
        else if (Bukkit.hasRecipe(TNT2_RECIPE)) Bukkit.removeRecipe(TNT2_RECIPE);

        if (lsp.getConfig().getBoolean("features.recipes.tnt4")) {
            var recipe = new ShapedRecipe(TNT4_RECIPE, ItemStack.of(Material.TNT));
            recipe.shape(
                    "psp",
                    "sgs",
                    "psp"
            );
            recipe.setIngredient('p', Material.PAPER);
            recipe.setIngredient('s', Material.SAND);
            recipe.setIngredient('g', Material.GUNPOWDER);

            if (!Bukkit.hasRecipe(TNT4_RECIPE)) Bukkit.addRecipe(recipe);
        }
        else if (Bukkit.hasRecipe(TNT4_RECIPE)) Bukkit.removeRecipe(TNT4_RECIPE);

        if (lsp.getConfig().getBoolean("features.recipes.cobweb")) {
            var recipe = new ShapedRecipe(COBWEB_RECIPE, ItemStack.of(Material.COBWEB));
            recipe.shape(
                    "s s",
                    " s ",
                    "s s"
            );
            recipe.setIngredient('s', Material.STRING);

            if (!Bukkit.hasRecipe(COBWEB_RECIPE)) Bukkit.addRecipe(recipe);
        }
        else if (Bukkit.hasRecipe(COBWEB_RECIPE)) Bukkit.removeRecipe(COBWEB_RECIPE);

        if (lsp.getConfig().getBoolean("features.recipes.spawner")) {
            var recipe = new ShapedRecipe(SPAWNER_RECIPE, ItemStack.of(Material.SPAWNER));
            recipe.shape(
                    "bbb",
                    "b b",
                    "bbb"
            );
            recipe.setIngredient('b', Material.IRON_BARS);

            if (!Bukkit.hasRecipe(SPAWNER_RECIPE)) Bukkit.addRecipe(recipe);
        }
        else if (Bukkit.hasRecipe(SPAWNER_RECIPE)) Bukkit.removeRecipe(SPAWNER_RECIPE);

        Bukkit.updateRecipes();
        for (var pI : Bukkit.getOnlinePlayers()) updatePlayer(pI);
    }

    private static void updatePlayerRecipe(Player player, NamespacedKey key) {
        if (Bukkit.hasRecipe(key)) player.discoverRecipe(key);
        else player.undiscoverRecipe(key);
    }

    public static void updatePlayer(Player player) {
        updatePlayerRecipe(player, ETABLE_RECIPE);
        updatePlayerRecipe(player, TNT0_RECIPE);
        updatePlayerRecipe(player, TNT2_RECIPE);
        updatePlayerRecipe(player, TNT4_RECIPE);
        updatePlayerRecipe(player, COBWEB_RECIPE);
        updatePlayerRecipe(player, SPAWNER_RECIPE);
    }


    public static void reload() {
        lsp.saveDefaultConfig();
        lsp.reloadConfig();

        lsp.getConfig().options().copyDefaults(true);

        new File(lsp.getDataFolder(), "skins").mkdirs();

        verify();
        lsp.saveConfig();

        execChanges();
        recipes();
    }
}
