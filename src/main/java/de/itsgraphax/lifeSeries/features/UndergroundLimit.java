package de.itsgraphax.lifeSeries.features;

import de.itsgraphax.lifeSeries.misc.text.NotifType;
import de.itsgraphax.lifeSeries.misc.text.Notifs;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.persistence.PersistentDataType;

import java.util.EnumSet;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

public class UndergroundLimit implements Listener {
    private static final NamespacedKey UNDERGROUND_SECONDS = new NamespacedKey(lsp, "underground_seconds");

    private static final EnumSet<Material> ORES = EnumSet.of(
            Material.COAL_ORE,
            Material.DEEPSLATE_COAL_ORE,
            Material.COPPER_ORE,
            Material.DEEPSLATE_COPPER_ORE,
            Material.IRON_ORE,
            Material.DEEPSLATE_IRON_ORE,
            Material.GOLD_ORE,
            Material.DEEPSLATE_GOLD_ORE,
            Material.DIAMOND_ORE,
            Material.DEEPSLATE_DIAMOND_ORE,
            Material.LAPIS_ORE,
            Material.DEEPSLATE_LAPIS_ORE,
            Material.REDSTONE_ORE,
            Material.DEEPSLATE_REDSTONE_ORE
    );

    public static int getUndergroundSeconds(Player player) {
        var result = player.getPersistentDataContainer()
                .get(UNDERGROUND_SECONDS, PersistentDataType.INTEGER);
        if (result == null) result = 0; // i am aware of getOrDefault but this is more :sparkles:***beautiful***:sparkles:
        return result;
    }

    public static void setUndergroundSeconds(Player player, int val) {
        player.getPersistentDataContainer()
                .set(UNDERGROUND_SECONDS, PersistentDataType.INTEGER, val);
    }


    public static void tick20() {
        if (!lsp.data.isRunning()) return;

        for (var pI : Bukkit.getOnlinePlayers()) {
            if (pI.getLocation().getY() > 40) continue;

            int undergroundSeconds = getUndergroundSeconds(pI);
            setUndergroundSeconds(pI, undergroundSeconds + 1);

            if (undergroundSeconds == lsp.getConfig().getInt("features.miningLimitSeconds", 1200)) pI.sendMessage(Notifs.create(NotifType.MINING, lsp.rt.fromConfig("features.miningLimitReached")));
        }
    }

    @EventHandler
    void onBreak(BlockBreakEvent event) {
        if (!ORES.contains(event.getBlock().getType())) return;

        var player = event.getPlayer();
        if (player.hasPermission("lifeseries.bypass.mining")) return;

        if (getUndergroundSeconds(player) < lsp.getConfig().getInt("features.miningLimitSeconds", 1200)) return;

        event.setCancelled(true);
        player.sendMessage(Notifs.create(NotifType.MINING, lsp.rt.fromConfig("features.miningLimitTriggered")));
    }
}
