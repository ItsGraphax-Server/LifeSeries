package de.itsgraphax.lifeSeries.misc;

import de.itsgraphax.lifeSeries.features.UndergroundLimit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataType;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

public class SessionManager implements Listener {
    private static final NamespacedKey LAST_RESET = new NamespacedKey(lsp, "last_reset");

    public static int getLastReset(Player player) {
        return player.getPersistentDataContainer().getOrDefault(LAST_RESET, PersistentDataType.INTEGER, -1);
    }

    public static void reset(Player player) {
        var pdc = player.getPersistentDataContainer();
        pdc.set(LAST_RESET, PersistentDataType.INTEGER, lsp.data.getSessionId());
        UndergroundLimit.setUndergroundSeconds(player, 0);
    }

    @EventHandler
    void onJoin(PlayerJoinEvent event) {
        if (getLastReset(event.getPlayer()) != lsp.data.getSessionId()) reset(event.getPlayer());
    }
}
