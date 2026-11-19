package de.itsgraphax.hiddenLife.features;

import de.itsgraphax.hiddenLife.misc.text.NotifType;
import de.itsgraphax.hiddenLife.misc.text.Notifs;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.meta.SpawnEggMeta;

import static de.itsgraphax.hiddenLife.HiddenLife.hlp;

public class SpawnerBlocker implements Listener {
    @EventHandler
    void onInteract(PlayerInteractEvent event) {
        if (event.getPlayer().hasPermission("hl.bypass.spawner")) return;

        Block block = event.getClickedBlock();

        if (block == null ||
                block.getType() != Material.SPAWNER ||
                event.getItem() == null) return;

        if (!(event.getItem().getItemMeta() instanceof SpawnEggMeta meta)) return;

        var spawnedEntity = meta.getSpawnedEntity();
        if (spawnedEntity == null) return;
        var name = spawnedEntity.getEntityType().name();

        if (!hlp.getConfig().getStringList("features.blockedSpawners").contains(name)) return;

        event.getPlayer().sendMessage(Notifs.makeNotif(NotifType.LOCKED, hlp.rt.fromConfig("feature.spawnerBlock.blocked")));
    }
}
