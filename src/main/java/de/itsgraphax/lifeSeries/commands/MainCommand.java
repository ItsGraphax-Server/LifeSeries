package de.itsgraphax.lifeSeries.commands;

import de.itsgraphax.lifeSeries.misc.ConfigReloader;
import de.itsgraphax.lifeSeries.misc.text.NotifType;
import de.itsgraphax.lifeSeries.misc.text.Notifs;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

@Command("lifeseries")
@Aliases("ls")
@Permission("lifeseries.command.main")
public class MainCommand {
    @Executes("reload")
    void reload(CommandSender s) {
        ConfigReloader.reload();

        s.sendMessage(Notifs.create(NotifType.COMMAND_SUCCESS, lsp.rt.fromConfig("command.main.reload")));
    }
}
