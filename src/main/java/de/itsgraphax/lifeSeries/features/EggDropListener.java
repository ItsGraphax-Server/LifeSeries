package de.itsgraphax.lifeSeries.features;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Mob;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

public final class EggDropListener implements Listener {
    private static final Random rand = new Random();

    @EventHandler
    void onEntityDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) return;

        if (mob.fromMobSpawner() && lsp.getConfig().getBoolean("disableSpawnerEggs")) return;

        Material egg = Bukkit.getItemFactory().getSpawnEgg(mob.getType());

        double dropChance = lsp.getConfig().getDouble("features.mobEggDropChance");
        if (egg == null || rand.nextDouble() >= dropChance) return;

        event.getDrops().add(ItemStack.of(egg));
    }
}
