package de.itsgraphax.lifeSeries;

import de.itsgraphax.grphxLib.utils.DataManager;
import de.itsgraphax.lifeSeries.misc.SessionManager;
import de.itsgraphax.lifeSeries.misc.Utils;
import de.itsgraphax.lifeSeries.features.PauseListener;
import org.bukkit.Bukkit;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

public final class LifeSeriesData extends DataManager {
    public LifeSeriesData() {
        super("data.yml", lsp);

        running = data.getBoolean("running", false);
        sessionId = data.getInt("sessionId", 0);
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


    private int sessionId;

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
        data.set("sessionId", sessionId);
        save();

        for (var pI : Bukkit.getOnlinePlayers()) SessionManager.reset(pI);
    }
}

