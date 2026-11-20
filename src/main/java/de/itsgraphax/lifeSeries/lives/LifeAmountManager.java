package de.itsgraphax.lifeSeries.lives;

import de.itsgraphax.lifeSeries.misc.Utils;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scoreboard.Team;

import java.util.Date;

import static de.itsgraphax.lifeSeries.LifeSeries.hlp;

public final class LifeAmountManager {
    private static final NamespacedKey LIFE_AMOUNT_KEY = new NamespacedKey(hlp, "lifeAmount");

    public static void setLives(Player player, int amount) {
        if (amount < 1) {
            unsetLives(player);
            return;
        }

        player.getPersistentDataContainer()
                .set(LIFE_AMOUNT_KEY, PersistentDataType.INTEGER, amount);
        updatePlayer(player);
    }

    public static int getLives(Player player) {
        return player.getPersistentDataContainer()
                .getOrDefault(LIFE_AMOUNT_KEY, PersistentDataType.INTEGER, 0);
    }

    public static void unsetLives(Player player) {
        player.getPersistentDataContainer()
                .remove(LIFE_AMOUNT_KEY);
        updatePlayer(player);
    }


    static void removeLife(Player player) {

        var lives = LifeAmountManager.getLives(player);

        lives--;
        LifeAmountManager.setLives(player, lives);

        if (lives > 0) {
            Utils.playGlobalSound(Key.key("entity.wither.hurt"));
        } else {
            Utils.playGlobalSound(Key.key("entity.wither.death"));
            if (!player.isOp()) player.ban("You have run out of lives!", (Date) null, null, true);
            else player.setGameMode(GameMode.SPECTATOR);
        }
    }


    static TextColor getColor(int lives) {
        if (lives < 0 || lives > hlp.getConfig().getInt("lives.amount"))
            throw new RuntimeException("Tried to get color of an impossible amount of lives");

        var colors = hlp.getConfig().getStringList("lives.colors");
        return TextColor.fromHexString(
                colors.get(lives)
        );
    }

    static void setColor(Player player, TextColor color) {
        var nearest = NamedTextColor.nearestTo(color);

        var scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();

        String teamName = "color_" + nearest.toString().toLowerCase();
        Team team = scoreboard.getTeam(teamName);
        if (team == null) {
            team = scoreboard.registerNewTeam(teamName);
            team.color(nearest);
        }
        team.addEntry(player.getName());

        player.displayName(player.displayName().color(color));
        player.playerListName(player.displayName().color(color));
    }

    static void updatePlayer(Player player) {
        var lives = getLives(player);

        player.setPlayerListOrder(lives > 0 ? lives : 99999);
        setColor(player, getColor(lives));

        if (lives == 0) {
            for (var pI : Bukkit.getOnlinePlayers()) {
                if (getLives(pI) == 0) continue;
                pI.unlistPlayer(player);
            }
        } else {
            for (var pI : Bukkit.getOnlinePlayers()) {
                pI.listPlayer(player);
            }
        }
    }
}
