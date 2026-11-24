package de.itsgraphax.lifeSeries.commands;

import de.itsgraphax.lifeSeries.misc.text.NotifType;
import de.itsgraphax.lifeSeries.misc.text.Notifs;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Description;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

@Command("session")
@Description("View and modify the current session id")
@Permission("lifeseries.command.session")
public class SessionCommand {
    @Executes("query")
    @Permission("lifeseries.command.session.query")
    void query(CommandSender s) {
        s.sendMessage(Notifs.create(NotifType.COMMAND_SUCCESS, lsp.rt.fromConfig(
                "command.session.query",
                "ID", String.valueOf(lsp.data.getSessionId())
        )));
    }

    @Executes("set")
    @Permission("lifeseries.command.session.set")
    void set(CommandSender s, int sessionId) {
        lsp.data.setSessionId(sessionId);

        s.sendMessage(Notifs.create(NotifType.COMMAND_SUCCESS, lsp.rt.fromConfig(
                "command.session.set",
                "ID", String.valueOf(sessionId)
        )));
    }

    @Executes("next")
    @Permission("lifeseries.command.session.set")
    void next(CommandSender s) {
        var nextId = lsp.data.getSessionId() + 1;

        lsp.data.setSessionId(nextId);

        s.sendMessage(Notifs.create(NotifType.COMMAND_SUCCESS, lsp.rt.fromConfig(
                "command.session.next",
                "ID", String.valueOf(nextId)
        )));
    }
}
