package de.itsgraphax.lifeSeries.lives;

import com.destroystokyo.paper.profile.ProfileProperty;
import de.itsgraphax.lifeSeries.LifeSeriesData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.mineskin.JsoupRequestHandler;
import org.mineskin.MineSkinClient;
import org.mineskin.data.JobReference;
import org.mineskin.data.Visibility;
import org.mineskin.exception.MineSkinRequestException;
import org.mineskin.request.GenerateRequest;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

public class PlayerSkinSetter {
    private static final String USER_AGENT = String.format("%s/%s (+https://github.com/ItsGraphax-Server/LifeSeries)",
            lsp.getPluginMeta().getName(),
            lsp.getPluginMeta().getVersion());
    private static final String API_KEY = lsp.getConfig().getString("mineskin-key");
    private static final File SKIN_FOLDER = new File(lsp.getDataFolder(), "skins");

    private static final MineSkinClient client = MineSkinClient.builder()
            .requestHandler(JsoupRequestHandler::new)
            .userAgent(USER_AGENT)
            .apiKey(API_KEY)
            .build();


    private static String sha256(File file) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(Files.readAllBytes(file.toPath()));

            return HexFormat.of().formatHex(hash);
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }


    public static void setSkin(Player player, String path) {
        if (API_KEY == null || API_KEY.isBlank()) return;

        File file = new File(SKIN_FOLDER, path + ".png");

        if (!file.exists()) return;

        generateSkin(file, path)
                .thenAccept(prop -> Bukkit.getScheduler().runTask(lsp, () -> {
                    if (!player.isOnline()) return;

                    var profile = player.getPlayerProfile();
                    profile.setProperty(prop);
                    player.setPlayerProfile(profile);
                }));
    }


    private static CompletableFuture<ProfileProperty> generateSkin(File file, String name) {
        var hash = sha256(file);
        var cache = lsp.data.getCachedSkin(name);
        if (cache != null && cache.sha256().equals(hash)) return CompletableFuture.completedFuture(cache.toProperty());

        var request = GenerateRequest.upload(file)
                .name(UUID.randomUUID().toString())
                .visibility(Visibility.UNLISTED);

        var future = new CompletableFuture<ProfileProperty>();
        client.queue().submit(request)
                // the reason im casting here is because intellij somehow forgets its a fucking JobReference and gives me big bad red text
                .thenCompose(queueResponse -> (CompletableFuture<JobReference>) queueResponse.getJob().waitForCompletion(client))
                .thenCompose(jobResponse -> jobResponse.getOrLoadSkin(client))
                .thenAccept(skinInfo -> {
                    var data = skinInfo.texture().data();
                    final var newCache = new LifeSeriesData.CachedSkin(hash, data.value(), data.signature());

                    Bukkit.getScheduler().runTask(lsp, () -> lsp.data.setCachedSkin(name, newCache));

                    future.complete(newCache.toProperty());
                })
                .exceptionally(throwable -> {
                    lsp.logger.error("Error: ", throwable);

                    if (throwable instanceof CompletionException completionException)
                        throwable = completionException.getCause();


                    if (throwable instanceof MineSkinRequestException requestException) {
                        var response = requestException.getResponse();
                        for (var error : response.getErrors()) {
                            lsp.logger.error("{}: {}", error.code(), error.message());
                        }
                    }

                    future.completeExceptionally(throwable);

                    return null;
                });

        return future;
    }
}
