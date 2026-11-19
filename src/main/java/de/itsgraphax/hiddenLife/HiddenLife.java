package de.itsgraphax.hiddenLife;

import de.itsgraphax.grphxLib.shorthands.OnEnable;
import de.itsgraphax.grphxLib.utils.RichText;
import de.itsgraphax.hiddenLife.commands.*;
import de.itsgraphax.hiddenLife.features.ChestLockListener;
import de.itsgraphax.hiddenLife.features.EggDropListener;
import de.itsgraphax.hiddenLife.features.SpawnerBlocker;
import de.itsgraphax.hiddenLife.lives.LifeListener;
import de.itsgraphax.hiddenLife.misc.ConfigReloader;
import de.itsgraphax.hiddenLife.session.PauseListener;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class HiddenLife extends JavaPlugin {
    public static HiddenLife hlp;

    public final HLData data;

    public final ComponentLogger logger = getComponentLogger();
    public final RichText.RichConfigText rt = new RichText.RichConfigText(this);

    public HiddenLife() {
        hlp = this;

        data = new HLData();
    }

    @Override
    public void onEnable() {
        ConfigReloader.reload();

        OnEnable.registerEvents(
                this,
                new LifeListener(),
                new PauseListener(),
                new ChestLockListener(),
                new EggDropListener(),
                new SpawnerBlocker()
        );

        OnEnable.registerCommands(
                this,
                MainCommandBrigadier::register,
                LivesCommandBrigadier::register,
                PauseCommandBrigadier::register,
                UnpauseCommandBrigadier::register,
                SetupCommandBrigadier::register
        );

        Bukkit.getScheduler().runTaskTimer(this, PauseListener::tick, 1, 1);
    }


}
