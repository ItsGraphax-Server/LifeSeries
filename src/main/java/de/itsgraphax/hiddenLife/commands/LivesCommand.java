package de.itsgraphax.hiddenLife.commands;

import de.itsgraphax.hiddenLife.lives.LifeAmountManager;
import de.itsgraphax.hiddenLife.misc.text.NotifType;
import de.itsgraphax.hiddenLife.misc.text.Notifs;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.Subcommand;
import net.strokkur.commands.paper.Description;
import net.strokkur.commands.permission.Permission;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static de.itsgraphax.hiddenLife.HiddenLife.hlp;

@Command("lives")
@Description("Manage players' lives")
@Permission("hl.command.lives")
public class LivesCommand {
    @Executes("query")
    @Permission("hl.command.lives.query")
    void query(CommandSender s, Player player) {
        s.sendMessage(Notifs.makeNotif(NotifType.COMMAND_SUCCESS, hlp.rt.fromConfig(
                "command.lives.query",
                "PLAYER", player.getName(),
                "LIVES", String.valueOf(LifeAmountManager.getLives(player))
        )));
    }

    @Subcommand("set")
    @Permission("hl.command.lives.set")
    static class SetSub {
        @Executes
        void set(CommandSender s, Player player, int amount) {
            LifeAmountManager.setLives(player, amount);
            s.sendMessage(Notifs.makeNotif(NotifType.COMMAND_SUCCESS, hlp.rt.fromConfig(
                    "command.lives.set",
                    "PLAYER", player.getName(),
                    "LIVES", String.valueOf(amount)
            )));
        }

        @Executes
        void unset(CommandSender s, Player player) {
            LifeAmountManager.unsetLives(player);
            s.sendMessage(Notifs.makeNotif(NotifType.COMMAND_SUCCESS, hlp.rt.fromConfig(
                    "command.lives.unset",
                    "PLAYER", player.getName()
            )));
        }
    }
}

