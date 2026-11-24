package de.itsgraphax.lifeSeries.features;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.Nullable;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

public final class PauseListener implements Listener {
    // boss bar
    public static final BossBar bar = BossBar.bossBar(Component.text("Game Paused"), 1f, BossBar.Color.RED, BossBar.Overlay.NOTCHED_6);

    @EventHandler
    void onJoin(PlayerJoinEvent event) {
        if (!lsp.data.isRunning()) event.getPlayer().showBossBar(bar);
    }

    // blindness
    private static final PotionEffect blindness = new PotionEffect(PotionEffectType.BLINDNESS, 40, 255);

    public static void tick() {
        for (var pI : Bukkit.getOnlinePlayers()) {
            if (shouldntBlock(pI) == null) continue;
            pI.addPotionEffect(blindness);
        }
    }


    // util
    private static @Nullable Player shouldntBlock(PlayerEvent event) {
        return shouldntBlock(event.getPlayer());
    }

    private static @Nullable Player shouldntBlock(Entity entity) {
        if (!(entity instanceof Player player)) return null;

        boolean running = lsp.data.isRunning();
        boolean spectator = player.getGameMode() != GameMode.SPECTATOR;
        boolean perm = player.hasPermission("lifeseries.bypass.pause");

        return (running && spectator) || perm ? null : player;
    }


    // action block
    @EventHandler
    void onMove(PlayerMoveEvent event) {
        Player player = shouldntBlock(event);
        if (player == null) return;

        player.setFallDistance(0); // don't make the player die just because hes falling while frozen

        // don't cancel if just rotation or jumping/falling
        var normalizedFrom = event.getFrom().clone().setRotation(0, 0);
        var normalizedTo = event.getTo().clone().setRotation(0, 0);
        normalizedFrom.setY(0);
        normalizedTo.setY(0);

        if (normalizedFrom.equals(normalizedTo)) return;

        event.setCancelled(true);
    }

    @EventHandler
    void onTeleport(PlayerTeleportEvent event) {
        if (shouldntBlock(event) == null ||
                event.getCause() == PlayerTeleportEvent.TeleportCause.PLUGIN) return;
        event.setCancelled(true);
    }

    @EventHandler
    void onInteract(PlayerInteractEvent event) {
        if (shouldntBlock(event) == null) return;
        event.setCancelled(true);
    }

    @EventHandler
    void onDamage(EntityDamageEvent event) {
        if (shouldntBlock(event.getEntity()) == null) return;
        event.setCancelled(true);
    }

    @EventHandler
    void onBlockBreak(BlockBreakEvent event) {
        if (shouldntBlock(event.getPlayer()) == null) return;
        event.setCancelled(true);
    }

    @EventHandler
    void onBucketFill(PlayerBucketFillEvent event) {
        if (shouldntBlock(event) == null) return;
        event.setCancelled(true);
    }
}
