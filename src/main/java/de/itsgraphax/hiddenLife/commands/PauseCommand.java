package de.itsgraphax.hiddenLife.commands;

import de.itsgraphax.hiddenLife.misc.Utils;
import de.itsgraphax.hiddenLife.misc.text.NotifType;
import de.itsgraphax.hiddenLife.misc.text.Notifs;
import net.kyori.adventure.key.Key;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Description;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static de.itsgraphax.hiddenLife.HiddenLife.hlp;

@Command("pause")
@Description("Pauses the game and players")
@Permission("hl.command.pause")
public class PauseCommand {
    @Executes
    void pause(CommandSender s) {
        if (!hlp.data.isRunning()) {
            s.sendMessage(Notifs.makeNotif(NotifType.COMMAND_ERROR, hlp.rt.fromConfig("command.pause.alreadyPaused")));
            return;
        }

        s.sendMessage(Notifs.makeNotif(NotifType.COMMAND_SUCCESS, hlp.rt.fromConfig("command.pause.pausing")));

        hlp.data.setRunning(false);
        Utils.playGlobalSound(Key.key("block.respawn_anchor.deplete"));
    }
}
