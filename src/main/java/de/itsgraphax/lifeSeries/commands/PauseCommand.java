package de.itsgraphax.lifeSeries.commands;

import de.itsgraphax.lifeSeries.misc.Utils;
import de.itsgraphax.lifeSeries.misc.text.NotifType;
import de.itsgraphax.lifeSeries.misc.text.Notifs;
import net.kyori.adventure.key.Key;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Description;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

@Command("pause")
@Description("Pauses the game and players")
@Permission("lifeseries.command.pause")
public class PauseCommand {
    @Executes
    void pause(CommandSender s) {
        if (!lsp.data.isRunning()) {
            s.sendMessage(Notifs.create(NotifType.COMMAND_ERROR, lsp.rt.fromConfig("command.pause.alreadyPaused")));
            return;
        }

        s.sendMessage(Notifs.create(NotifType.COMMAND_SUCCESS, lsp.rt.fromConfig("command.pause.pausing")));

        lsp.data.setRunning(false);
        Utils.playGlobalSound(Key.key("block.respawn_anchor.deplete"));
    }
}
