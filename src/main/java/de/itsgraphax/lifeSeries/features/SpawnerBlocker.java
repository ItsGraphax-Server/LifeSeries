package de.itsgraphax.lifeSeries.features;

import de.itsgraphax.lifeSeries.misc.text.NotifType;
import de.itsgraphax.lifeSeries.misc.text.Notifs;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

public final class SpawnerBlocker implements Listener {
    @EventHandler
    void onInteract(PlayerInteractEvent event) {
        if (event.getPlayer().hasPermission("lifeseries.bypass.spawner")) return;

        Block block = event.getClickedBlock();

        ItemStack item = event.getItem();
        if (block == null ||
                block.getType() != Material.SPAWNER ||
                item == null) return;

        var blockedSpawners = lsp.getConfig().getStringList("features.blockedSpawnerItems");
        if (!blockedSpawners.contains(item.getType().name())) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(Notifs.create(NotifType.LOCKED, lsp.rt.fromConfig("features.spawnerBlocked")));
    }
}
