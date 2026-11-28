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

import java.util.Random;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

@Command("setup")
@Description("Sets up players with the default amount of lives, in survival mode in a random location")
@Permission("lifeseries.command.setup")
public class SetupCommand {
    private static final Random rand = new Random();

    @Executes()
    void setup(CommandSender s, Player[] players) {
        var result = true;
        var rtp = lsp.getConfig().getBoolean("lives.rtp");
        int defaultMin = lsp.getConfig().getInt("lives.default.min");
        int defaultMax = lsp.getConfig().getInt("lives.default.max");

        for (var player : players) {
            LifeAmountManager.setLives(player, rand.nextInt(defaultMin, defaultMax + 1));

            player.setGameMode(GameMode.SURVIVAL);

            if (rtp) {
                var wb = Bukkit.getServer().getRespawnWorld().getWorldBorder();
                result = RtpUtil.rtp(player, wb.getCenter(), Math.min((int) wb.getSize() / 2, 5000)) && result;
            }
        }

        if (!result)
            s.sendMessage(Notifs.create(NotifType.COMMAND_ERROR, lsp.rt.fromConfig("command.setup.rtpFailed")));
        s.sendMessage(Notifs.create(NotifType.COMMAND_SUCCESS, lsp.rt.fromConfig("command.setup.done")));
    }
}
