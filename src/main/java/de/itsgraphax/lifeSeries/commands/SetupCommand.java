package de.itsgraphax.lifeSeries.commands;

import de.itsgraphax.lifeSeries.lives.LifeAmountManager;
import de.itsgraphax.lifeSeries.misc.RtpUtil;
import de.itsgraphax.lifeSeries.misc.text.NotifType;
import de.itsgraphax.lifeSeries.misc.text.Notifs;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Description;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static de.itsgraphax.lifeSeries.LifeSeries.hlp;

@Command("setup")
@Description("Sets up a player with the default amount of lives, in survival mode in a random location")
@Permission("lifeseries.command.setup")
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
