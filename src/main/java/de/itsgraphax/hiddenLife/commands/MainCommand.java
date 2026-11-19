package de.itsgraphax.hiddenLife.commands;

import de.itsgraphax.hiddenLife.misc.ConfigReloader;
import de.itsgraphax.hiddenLife.misc.text.NotifType;
import de.itsgraphax.hiddenLife.misc.text.Notifs;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static de.itsgraphax.hiddenLife.HiddenLife.hlp;

@Command("hiddenlife")
@Aliases("hl")
@Permission("hl.command.main")
public class MainCommand {
    @Executes("reload")
    void reload(CommandSender s) {
        ConfigReloader.reload();

        s.sendMessage(Notifs.makeNotif(NotifType.COMMAND_SUCCESS, hlp.rt.fromConfig("command.main.reload")));
    }
}
