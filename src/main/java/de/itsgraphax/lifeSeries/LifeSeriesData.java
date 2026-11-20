package de.itsgraphax.lifeSeries;

import de.itsgraphax.grphxLib.utils.DataManager;
import de.itsgraphax.lifeSeries.misc.Utils;
import de.itsgraphax.lifeSeries.features.PauseListener;
import org.bukkit.Bukkit;

import static de.itsgraphax.lifeSeries.LifeSeries.hlp;

public final class LifeSeriesData extends DataManager {
    public LifeSeriesData() {
        super("data.yml", hlp);

        running = data.getBoolean("running", false);
        Bukkit.getServerTickManager().setFrozen(!running);
    }


    private boolean running;

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
        data.set("running", running);
        save();

        Bukkit.getServerTickManager().setFrozen(!running);
        if (running) Utils.onlineAudience().hideBossBar(PauseListener.bar);
        else Utils.onlineAudience().showBossBar(PauseListener.bar);
    }
}

