package de.itsgraphax.lifeSeries.features;

import de.itsgraphax.lifeSeries.misc.ConfigReloader;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class RecipeUnlocker implements Listener {
    @EventHandler
    void onJoin(PlayerJoinEvent event) {
        ConfigReloader.updatePlayer(event.getPlayer());
    }
}
