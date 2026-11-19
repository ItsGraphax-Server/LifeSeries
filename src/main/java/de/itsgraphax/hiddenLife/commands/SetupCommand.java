package de.itsgraphax.hiddenLife.commands;

import de.itsgraphax.hiddenLife.lives.LifeAmountManager;
import de.itsgraphax.hiddenLife.misc.RtpUtil;
import de.itsgraphax.hiddenLife.misc.text.NotifType;
import de.itsgraphax.hiddenLife.misc.text.Notifs;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Description;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static de.itsgraphax.hiddenLife.HiddenLife.hlp;

@Command("setup")
@Description("Sets up a player with the default amount of lives, in survival mode in a random location")
@Permission("hl.command.setup")
public class SetupCommand {
    @Executes()
    void setup(CommandSender s, Player player) {
        LifeAmountManager.setLives(player, hlp.getConfig().getInt("lives.amount"));

        player.setGameMode(GameMode.SURVIVAL);

        var wb = Bukkit.getServer().getRespawnWorld().getWorldBorder();
        var result = RtpUtil.rtp(player, wb.getCenter(), Math.min((int) wb.getSize() / 2, 5000));

        if (!result)
            s.sendMessage(Notifs.makeNotif(NotifType.COMMAND_ERROR, hlp.rt.fromConfig("command.setup.rtpFailed",
                    "PLAYER", player.getName())));
        s.sendMessage(Notifs.makeNotif(NotifType.COMMAND_SUCCESS, hlp.rt.fromConfig("command.setup.done",
                "PLAYER", player.getName())));
    }
}
