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

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

public final class LifeAmountManager {
    private static final NamespacedKey LIFE_AMOUNT_KEY = new NamespacedKey(lsp, "life_amount");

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
        var colors = lsp.getConfig().getStringList("lives.colors");
        if (lives < 0 || lives >= colors.size())
            throw new RuntimeException("Tried to get color of an impossible amount of lives");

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
            team.setCanSeeFriendlyInvisibles(false);
        }
        team.addEntry(player.getName());

        player.displayName(player.displayName().color(color));
        player.playerListName(player.displayName().color(color));
    }

    static void updatePlayer(Player player) {
        var lives = getLives(player);

        player.setPlayerListOrder(lives > 0 ? lives : 99999);

        var color = getColor(lives);
        setColor(player, color);
        PlayerSkinSetter.setSkin(player, String.format("%s/%s", player.getUniqueId(), color.asHexString()));

        if (lives == 0) player.setGameMode(GameMode.SPECTATOR);

    }
}
