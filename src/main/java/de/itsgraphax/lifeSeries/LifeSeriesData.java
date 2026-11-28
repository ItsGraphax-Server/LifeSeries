package de.itsgraphax.lifeSeries;

import com.destroystokyo.paper.profile.ProfileProperty;
import de.itsgraphax.grphxLib.utils.DataManager;
import de.itsgraphax.lifeSeries.features.PauseListener;
import de.itsgraphax.lifeSeries.features.SessionManager;
import de.itsgraphax.lifeSeries.misc.Utils;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.Nullable;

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


    public record CachedSkin(String sha256, String value, String signature) {
        public ProfileProperty toProperty() {
            return new ProfileProperty(
                    "textures",
                    value,
                    signature
            );
        }
    }

    public @Nullable LifeSeriesData.CachedSkin getCachedSkin(String name) {
        var sha256 = data.getString(String.format("skins.%s.sha256", name));
        var value = data.getString(String.format("skins.%s.value", name));
        var signature = data.getString(String.format("skins.%s.signature", name));

        if (sha256 == null || value == null || signature == null) return null;

        return new CachedSkin(sha256, value, signature);
    }

    public void setCachedSkin(String name, CachedSkin cache) {
        data.set(String.format("skins.%s.sha256", name), cache.sha256());
        data.set(String.format("skins.%s.value", name), cache.value());
        data.set(String.format("skins.%s.signature", name), cache.signature());
        save();
    }
}

