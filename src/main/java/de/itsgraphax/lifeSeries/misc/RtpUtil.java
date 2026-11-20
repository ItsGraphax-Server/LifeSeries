package de.itsgraphax.lifeSeries.misc;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Random;

public final class RtpUtil {
    private static final Random rand = new Random();

    private static final int MAX_ATTEMPTS = 5;
    private static final EnumSet<Material> DANGEROUS_BLOCKS = EnumSet.of(
            Material.LAVA,
            Material.MAGMA_BLOCK,
            Material.FIRE,
            Material.CAMPFIRE,
            Material.SOUL_CAMPFIRE,
            Material.COBWEB,
            Material.WATER,
            Material.BUBBLE_COLUMN,
            Material.POINTED_DRIPSTONE,
            Material.CACTUS,
            Material.SOUL_FIRE,
            Material.POWDER_SNOW,
            Material.SWEET_BERRY_BUSH,
            Material.WITHER_ROSE,
            Material.KELP,
            Material.KELP_PLANT,
            Material.SEAGRASS,
            Material.TALL_SEAGRASS,
            Material.NETHER_PORTAL,
            Material.END_PORTAL
    );

    public static boolean rtp(Player player, Location center, int radius) {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            var loc = tryLocation(center, radius);

            if (loc == null) continue;

            player.teleport(loc, PlayerTeleportEvent.TeleportCause.PLUGIN);
            return true;
        }
        return false;
    }

    private static @Nullable Location tryLocation(Location center, int radius) {
        int xOffset = center.getBlockX();
        int zOffset = center.getBlockZ();

        var x = rand.nextInt(xOffset - radius, xOffset + radius);
        var z = rand.nextInt(zOffset - radius, zOffset + radius);

        var upper = center.getWorld().getHighestBlockAt(x, z, HeightMap.MOTION_BLOCKING);

        if (DANGEROUS_BLOCKS.contains(upper.getType())) return null;

        return upper.getLocation().add(0.5, 1, 0.5);
    }
}
