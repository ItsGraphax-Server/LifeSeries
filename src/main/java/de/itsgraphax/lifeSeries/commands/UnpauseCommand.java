package de.itsgraphax.lifeSeries.commands;

import de.itsgraphax.lifeSeries.misc.Utils;
import de.itsgraphax.lifeSeries.misc.text.NotifType;
import de.itsgraphax.lifeSeries.misc.text.Notifs;
import de.itsgraphax.lifeSeries.features.PauseListener;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Description;
import net.strokkur.commands.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;

import java.time.Duration;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

@Command("unpause")
@Description("Unpauses the game and players")
@Permission("lifeseries.command.unpause")
public class UnpauseCommand {
    private void unpauseTimer(int step) {
        if (step < 1) {
            lsp.data.setRunning(true);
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

    @Executes
    void unpause(CommandSender s, boolean instant) {
        if (lsp.data.isRunning()) {
            s.sendMessage(Notifs.create(NotifType.COMMAND_ERROR, lsp.rt.fromConfig("command.unpause.alreadyRunning")));
            return;
        }

        s.sendMessage(Notifs.create(NotifType.COMMAND_SUCCESS, lsp.rt.fromConfig("command.unpause.unpausing")));
        if (instant) {
            unpauseTimer(0);
        } else {
            var sc = Bukkit.getScheduler();

            unpauseTimer(3);
            sc.runTaskLater(lsp, _ -> unpauseTimer(2), 20);
            sc.runTaskLater(lsp, _ -> unpauseTimer(1), 40);
            sc.runTaskLater(lsp, _ -> unpauseTimer(0), 60);
        }
    }

    @Executes
    void unpause(CommandSender s) {
        unpause(s, false);
    }
}
