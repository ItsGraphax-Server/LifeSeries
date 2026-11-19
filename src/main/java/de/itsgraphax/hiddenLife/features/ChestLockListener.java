package de.itsgraphax.hiddenLife.features;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class ChestLockListener implements Listener {

    private static final PlainTextComponentSerializer TEXT = PlainTextComponentSerializer.plainText();

    private boolean canUnlock(Chest chest, ItemStack item) {
        Component chestName = chest.customName();

        if (chestName == null) return true;
        if (item == null || item.getType().isAir()) return false;

        String requiredName = TEXT.serialize(chestName);

        return requiredName.equals(TEXT.serialize(item.effectiveName()));
    }

    private void checkAllow(Player player, Chest chest, Cancellable event) {
        ItemStack heldItem = player.getInventory().getItemInMainHand();

        if (canUnlock(chest, heldItem)) return;

        event.setCancelled(true);
        player.sendMessage(Component.text("This chest is locked", NamedTextColor.RED));
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND
                || event.getAction() != Action.RIGHT_CLICK_BLOCK
                || event.getClickedBlock() == null
                || !(event.getClickedBlock().getState() instanceof Chest chest)) {
            return;
        }

        checkAllow(event.getPlayer(), chest, event);
    }

    @EventHandler
    public void onPlayerBreakBlock(BlockBreakEvent event) {
        if (!(event.getBlock().getState() instanceof Chest chest)) return;

        checkAllow(event.getPlayer(), chest, event);
    }


    @EventHandler
    void onHopper(InventoryMoveItemEvent event) {
        if (event.getSource().getHolder() instanceof Chest chest
                && chest.customName() != null) {
            event.setCancelled(true);
        }
    }


    private void removeNamedChests(List<Block> blocks) {
        blocks.removeIf(b -> (b.getState() instanceof Chest chest && chest.customName() != null));
    }

    @EventHandler
    void onBlockExplode(BlockExplodeEvent event) {
        removeNamedChests(event.blockList());
    }

    @EventHandler
    void onEntityExplode(EntityExplodeEvent event) {
        removeNamedChests(event.blockList());
    }
}
