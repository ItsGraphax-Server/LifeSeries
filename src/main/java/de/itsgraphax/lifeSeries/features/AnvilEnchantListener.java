package de.itsgraphax.lifeSeries.features;

import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;

import java.util.Set;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

public class AnvilEnchantListener implements Listener {
    @EventHandler
    void onAnvil(PrepareAnvilEvent event) {
        if (!lsp.getConfig().getBoolean("features.disableAnvilEnchants", true)) return;
        var player = event.getView().getPlayer();
        if (player.hasPermission("lifeseries.bypass.anvilEnchants")) return;

        var inv = event.getInventory();
        var first = inv.getFirstItem();
        var result = inv.getResult();
        if (first == null || result == null) return;

        if (first.matchesWithoutData(result, Set.of(DataComponentTypes.CUSTOM_NAME, DataComponentTypes.DAMAGE))) return;

        event.setResult(null);
    }
}
