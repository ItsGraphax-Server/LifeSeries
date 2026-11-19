package de.itsgraphax.hiddenLife;

import de.itsgraphax.grphxLib.utils.DataManager;
import de.itsgraphax.hiddenLife.misc.Utils;
import de.itsgraphax.hiddenLife.session.PauseListener;
import org.bukkit.Bukkit;

import static de.itsgraphax.hiddenLife.HiddenLife.hlp;

public class HLData extends DataManager {
    public HLData() {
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


    private int session = data.getInt("session", 0);

    public int getSessionId() {
        return session;
    }

    public void setSessionId(int session) {
        this.session = session;
        data.set("session", session);
        save();
    }
}

