package de.itsgraphax.lifeSeries;

import de.itsgraphax.grphxLib.shorthands.OnEnable;
import de.itsgraphax.grphxLib.utils.RichText;
import de.itsgraphax.lifeSeries.commands.*;
import de.itsgraphax.lifeSeries.features.*;
import de.itsgraphax.lifeSeries.lives.LifeListener;
import de.itsgraphax.lifeSeries.misc.ConfigReloader;
import de.itsgraphax.lifeSeries.features.SessionManager;
import de.itsgraphax.lifeSeries.features.RecipeUnlocker;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class LifeSeries extends JavaPlugin {
    public static LifeSeries lsp;

    public final LifeSeriesData data;

    public final ComponentLogger logger = getComponentLogger();
    public final RichText.RichConfigText rt = new RichText.RichConfigText(this);

    public LifeSeries() {
        lsp = this;

        data = new LifeSeriesData();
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
                new SpawnerBlocker(),
                new UndergroundLimit(),
                new SessionManager(),
                new AnvilEnchantListener(),
                new RecipeUnlocker()
        );

        OnEnable.registerCommands(
                this,
                MainCommandBrigadier::register,
                LivesCommandBrigadier::register,
                PauseCommandBrigadier::register,
                UnpauseCommandBrigadier::register,
                SetupCommandBrigadier::register,
                SessionCommandBrigadier::register
        );

        Bukkit.getScheduler().runTaskTimer(this, PauseListener::tick, 1, 1);
        Bukkit.getScheduler().runTaskTimer(this, UndergroundLimit::tick20, 1, 20);
    }


}
