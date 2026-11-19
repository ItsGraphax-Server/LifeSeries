package de.itsgraphax.hiddenLife.commands;

import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.RequiresOP;
import org.bukkit.command.CommandSender;

import static de.itsgraphax.hiddenLife.HiddenLife.hlp;

@Command("session")
@RequiresOP
public class SessionCommand {
    @Executes("start")
    void start(CommandSender s) {
        if (hlp.data.isRunning()) {
            s.sendMessage(hlp.rt.parse(
                    "<red>The game is currently unpaused! Please pause the game before starting the next session."
            ));
            return;
        }

        int nextSessionId = hlp.data.getSessionId() + 1;
        hlp.data.setSessionId(nextSessionId);

        s.sendMessage(hlp.rt.parse(
                "<green>Starting the next session. New id is {{ID}}",
                "ID", String.valueOf(nextSessionId)
        ));
    }

    @Executes("stop")
    void stop(CommandSender s) {
        if (!hlp.data.isRunning()) {
            s.sendMessage("");
        }
    }

    @Executes("id")
    void getId(CommandSender s) {
        s.sendMessage(hlp.rt.parse(
                "<green>The current session id is {{ID}}.",
                "ID", String.valueOf(hlp.data.getSessionId())
        ));
    }

    @Executes("id")
    void setId(CommandSender s, int id) {
        hlp.data.setSessionId(id);

        s.sendMessage(hlp.rt.parse(
                "<green>Set the current session id to {{ID}}",
                "ID", String.valueOf(id)
        ));
    }
}
