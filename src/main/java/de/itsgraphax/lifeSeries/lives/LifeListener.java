package de.itsgraphax.lifeSeries.lives;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

public final class LifeListener implements Listener {
    @EventHandler
    void onPlayerDeath(PlayerDeathEvent event) {
        LifeAmountManager.removeLife(event.getPlayer());

        int lives = LifeAmountManager.getLives(event.getPlayer());
        boolean keepInventory = lsp.getConfig().getBoolean("death.keepInventory");
        if (lives > 0 && keepInventory) {
            event.setKeepInventory(true);
            event.getDrops().clear();
        }
    }

    @EventHandler
    void onJoin(PlayerJoinEvent event) {
        LifeAmountManager.updatePlayer(event.getPlayer());
    }
}
