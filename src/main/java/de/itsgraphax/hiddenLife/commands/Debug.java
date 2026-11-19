package de.itsgraphax.hiddenLife.commands;

import de.itsgraphax.hiddenLife.lives.LifeAmountManager;
import de.itsgraphax.hiddenLife.misc.ConfigReloader;
import de.itsgraphax.hiddenLife.misc.RtpUtility;
import de.itsgraphax.hiddenLife.misc.Utils;
import de.itsgraphax.hiddenLife.session.PauseListener;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import net.strokkur.commands.Aliases;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.Subcommand;
import net.strokkur.commands.paper.RequiresOP;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.Duration;

import static de.itsgraphax.hiddenLife.HiddenLife.hlp;

@Command("hiddenlife")
@Aliases("hl")
@RequiresOP
public class Debug {
    @Subcommand("lives")
    static class LivesSub {
        @Executes("query")
        void query(CommandSender s, Player player) {
            s.sendMessage(String.format("%s", LifeAmountManager.getLives(player)));
        }

        @Executes("set")
        void set(CommandSender s, Player player, int amount) {
            LifeAmountManager.setLives(player, amount);
            s.sendMessage(String.format("Set the amount of lives of %s to %s", player.getName(), amount));
        }

        @Executes("set")
        void set(CommandSender s, Player player) {
            LifeAmountManager.unsetLives(player);
            s.sendMessage(String.format("Unset the amount of lives of %s", player.getName()));
        }
    }

    @Executes("setup")
    void setup(CommandSender s, Player player) {
        LifeAmountManager.setLives(player, hlp.getConfig().getInt("lives.amount"));

        player.setGameMode(GameMode.SURVIVAL);

        var wb = Bukkit.getServer().getRespawnWorld().getWorldBorder();
        var result = RtpUtility.rtp(player, wb.getCenter(), Math.min((int) wb.getSize() / 2, 5000));

        if (result) s.sendMessage(String.format(
                "Setup %s with the default amount of lives, set their gamemode to survival and teleported them randomly!",
                player.getName()));
        else s.sendMessage(String.format(
                "Setup %s with the default amount of lives, set their gamemode to survival but failed to find a safe rtp spot. Try runnign the command again!",
                player.getName()));
    }

    @Executes("pause")
    void pause(CommandSender s) {
        if (!hlp.data.isRunning()) {
            s.sendMessage("The server is already running!");
            return;
        }

        s.sendMessage("Pausing the server");

        hlp.data.setRunning(false);
        Utils.playGlobalSound(Key.key("block.respawn_anchor.deplete"));
    }


    private void unpauseTimer(int step) {
        if (step < 1) {
            hlp.data.setRunning(true);
            PauseListener.bar.progress(1f);
            Utils.playGlobalSound(Key.key("block.respawn_anchor.charge"));
        } else {
            PauseListener.bar.progress(1f / 3 * step);
            Utils.playGlobalSound(Key.key("block.end_portal_frame.fill"));
            Utils.onlineAudience().showTitle(Title.title(
                    Component.text(step).color(NamedTextColor.AQUA),
                    Component.text("Unpausing in..."),
                    Title.Times.times(Duration.ofSeconds(Math.max(step - 2, 0)),
                            Duration.ofSeconds(1), Duration.ofSeconds(1))
            ));
        }
    }

    @Executes("unpause")
    void unpause(CommandSender s, boolean instant) {
        if (hlp.data.isRunning()) {
            s.sendMessage("The server is already running");
            return;
        }

        if (instant) {
            s.sendMessage("Unpausing instantly");
            unpauseTimer(0);
        } else {
            s.sendMessage("Unpausing in 3 seconds");
            var sc = Bukkit.getScheduler();

            unpauseTimer(3);
            sc.runTaskLater(hlp, _ -> unpauseTimer(2), 20);
            sc.runTaskLater(hlp, _ -> unpauseTimer(1), 40);
            sc.runTaskLater(hlp, _ -> unpauseTimer(0), 60);
        }
    }

    @Executes("unpause")
    void unpause(CommandSender s) {
        unpause(s, false);
    }


    @Executes("reload")
    void reload(CommandSender s) {
        ConfigReloader.reload();
    }
}
