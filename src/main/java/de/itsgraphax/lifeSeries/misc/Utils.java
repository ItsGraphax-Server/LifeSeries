package de.itsgraphax.lifeSeries.misc;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Bukkit;

public final class Utils {
    public static Audience onlineAudience() {
        return Audience.audience(Bukkit.getOnlinePlayers());
    }

    public static void playGlobalSound(Key key) {
        onlineAudience().playSound(Sound.sound(key, Sound.Source.MASTER, 1, 1), Sound.Emitter.self());
    }
}
