package com.flavor.huhobot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/** 通过 Modrinth API 检查最新版本。 */
public final class UpdateChecker {

    private static final String API =
            "https://api.modrinth.com/v2/project/flavor-huhoBot-discord-bridge/version";

    private final FlavorDiscordBridge plugin;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final ObjectMapper mapper = new ObjectMapper();

    private volatile String latest;

    public UpdateChecker(FlavorDiscordBridge plugin) {
        this.plugin = plugin;
    }

    public CompletableFuture<Optional<String>> fetchLatestAsync() {
        String cached = latest;
        if (cached != null) {
            return CompletableFuture.completedFuture(Optional.of(cached));
        }
        HttpRequest request = HttpRequest.newBuilder(URI.create(API))
                .timeout(Duration.ofSeconds(8))
                .header("User-Agent", "Flavor-HuHoBot-Discord-Bridge/"
                        + plugin.getDescription().getVersion()
                        + " (https://huhobot.mcfwq.top)")
                .GET()
                .build();
        return http.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> parse(response.statusCode(), response.body()));
    }

    private Optional<String> parse(int status, String body) {
        if (status < 200 || status >= 300 || body == null || body.isBlank()) {
            return Optional.empty();
        }
        try {
            JsonNode root = mapper.readTree(body);
            if (!root.isArray() || root.isEmpty()) {
                return Optional.empty();
            }
            String value = root.get(0).path("version_number").asText("").trim();
            if (value.isEmpty()) {
                return Optional.empty();
            }
            latest = value;
            return Optional.of(value);
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }

    public void checkOnStartup() {
        if (!plugin.config().checkUpdate()) {
            return;
        }
        String current = plugin.getDescription().getVersion();
        fetchLatestAsync().thenAccept(result -> {
            if (result.isEmpty() || !isNewer(result.get(), current)) {
                return;
            }
            String text = plugin.messages().get("update-available",
                    Map.of("current", current, "latest", result.get()));
            plugin.getLogger().info(Text.plain(Text.component(text)));
        });
    }

    public static boolean isNewer(String candidate, String current) {
        String[] left = candidate.replaceFirst("^[vV]", "").split("[.\\-+]");
        String[] right = current.replaceFirst("^[vV]", "").split("[.\\-+]");
        int length = Math.max(left.length, right.length);
        for (int i = 0; i < length; i++) {
            String a = i < left.length ? left[i] : "0";
            String b = i < right.length ? right[i] : "0";
            int compare;
            try {
                compare = Integer.compare(Integer.parseInt(a), Integer.parseInt(b));
            } catch (NumberFormatException ignored) {
                compare = a.compareTo(b);
            }
            if (compare != 0) {
                return compare > 0;
            }
        }
        return false;
    }
}
