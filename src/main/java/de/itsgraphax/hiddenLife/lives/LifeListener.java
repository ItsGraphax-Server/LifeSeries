package de.itsgraphax.hiddenLife.lives;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import static de.itsgraphax.hiddenLife.HiddenLife.hlp;

public class LifeListener implements Listener {
    @EventHandler
    void onPlayerDeath(PlayerDeathEvent event) {
        LifeAmountManager.removeLife(event.getPlayer());

        int lives = LifeAmountManager.getLives(event.getPlayer());
        boolean keepInventory = hlp.getConfig().getBoolean("death.keepInventory");
        if (lives > 0 && keepInventory) {
            event.setKeepInventory(true);
            event.getDrops().clear();
        }
    }

    @EventHandler
    void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        LifeAmountManager.updatePlayer(player);

        if (LifeAmountManager.getLives(player) == 0) {
            player.setGameMode(GameMode.SPECTATOR);
            event.joinMessage(null);
        } else {
            for (var pI : Bukkit.getOnlinePlayers()) {
                if (LifeAmountManager.getLives(player) == 0) {
                    player.unlistPlayer(pI);
                }
            }
        }
    }

    @EventHandler
    void onLeave(PlayerQuitEvent event) {
        if (LifeAmountManager.getLives(event.getPlayer()) == 0) {
            event.quitMessage(null);
        }
    }
}
