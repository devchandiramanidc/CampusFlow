package com.sms.util;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lightweight, non-blocking Gemini REST API client using Java's built-in HttpClient.
 * Designed for zero impact on main UI/CRUD response time:
 * - Uses a shared daemon thread pool and HTTP/2 connection pooling.
 * - Enforces strict connect (4s) and request (12s) timeouts.
 * - Caches responses in-memory with a configurable TTL for instant repeat lookups.
 */
public class GeminiClient {

    private static final String DEFAULT_MODEL = "gemini-2.5-flash";
    private static final String API_BASE = "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final long CACHE_TTL_MS = 5 * 60 * 1000L; // 5 minutes

    private static GeminiClient instance;

    private final HttpClient httpClient;
    private final ExecutorService executor;
    private final ConcurrentHashMap<String, CacheEntry> cache;
    private final String apiKey;
    private final String model;

    private GeminiClient() {
        this.executor = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "sms-gemini-worker");
            t.setDaemon(true);
            return t;
        });

        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .connectTimeout(Duration.ofSeconds(4))
                .executor(this.executor)
                .build();

        this.cache = new ConcurrentHashMap<>();

        Properties props = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (Exception ignored) {
        }

        String envKey = System.getenv("GEMINI_API_KEY");
        String propKey = props.getProperty("gemini.api.key", "").trim();
        this.apiKey = (envKey != null && !envKey.trim().isEmpty()) ? envKey.trim() : propKey;

        String propModel = props.getProperty("gemini.model", "").trim();
        this.model = propModel.isEmpty() ? DEFAULT_MODEL : propModel;
    }

    public static synchronized GeminiClient getInstance() {
        if (instance == null) {
            instance = new GeminiClient();
        }
        return instance;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty();
    }

    public String getModel() {
        return model;
    }

    /**
     * Sends a prompt asynchronously to the Gemini generateContent endpoint.
     * Returns immediately with a CompletableFuture. Cached prompts resolve in <1ms.
     */
    public CompletableFuture<String> generateTextAsync(String cacheKey, String prompt) {
        if (!isConfigured()) {
            return CompletableFuture.completedFuture(null);
        }

        if (cacheKey != null) {
            CacheEntry entry = cache.get(cacheKey);
            if (entry != null && !entry.isExpired()) {
                return CompletableFuture.completedFuture(entry.value);
            }
        }

        String url = API_BASE + model + ":generateContent?key=" + apiKey;
        String payload = buildRequestJson(prompt);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(12))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() >= 200 && response.statusCode() < 300) {
                        String text = extractTextFromGeminiJson(response.body());
                        if (text != null && !text.isEmpty() && cacheKey != null) {
                            cache.put(cacheKey, new CacheEntry(text, System.currentTimeMillis() + CACHE_TTL_MS));
                        }
                        return text;
                    }
                    return null;
                })
                .exceptionally(ex -> null);
    }

    public void invalidateCachePrefix(String prefix) {
        if (prefix == null) return;
        cache.keySet().removeIf(k -> k.startsWith(prefix));
    }

    public void clearCache() {
        cache.clear();
    }

    private static String buildRequestJson(String prompt) {
        return "{\"contents\":[{\"parts\":[{\"text\":\"" + escapeJson(prompt) + "\"}]}],"
                + "\"generationConfig\":{\"temperature\":0.4,\"maxOutputTokens\":512}}";
    }

    private static String escapeJson(String text) {
        if (text == null) return "";
        StringBuilder sb = new StringBuilder(text.length() + 16);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    /**
     * Minimal, allocation-light JSON extractor for Gemini's response:
     * candidates[0].content.parts[0].text
     */
    static String extractTextFromGeminiJson(String json) {
        if (json == null || json.isEmpty()) return null;
        int candidatesIdx = json.indexOf("\"candidates\"");
        if (candidatesIdx < 0) return null;

        int textKeyIdx = json.indexOf("\"text\"", candidatesIdx);
        if (textKeyIdx < 0) return null;

        int colonIdx = json.indexOf(':', textKeyIdx + 6);
        if (colonIdx < 0) return null;

        int startQuote = json.indexOf('"', colonIdx + 1);
        if (startQuote < 0) return null;

        StringBuilder out = new StringBuilder();
        boolean escaped = false;
        for (int i = startQuote + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) {
                switch (c) {
                    case '"':  out.append('"'); break;
                    case '\\': out.append('\\'); break;
                    case '/':  out.append('/'); break;
                    case 'b':  out.append('\b'); break;
                    case 'f':  out.append('\f'); break;
                    case 'n':  out.append('\n'); break;
                    case 'r':  out.append('\r'); break;
                    case 't':  out.append('\t'); break;
                    case 'u':
                        if (i + 4 < json.length()) {
                            String hex = json.substring(i + 1, i + 5);
                            try {
                                out.append((char) Integer.parseInt(hex, 16));
                                i += 4;
                            } catch (NumberFormatException ignored) {
                                out.append("\\u").append(hex);
                                i += 4;
                            }
                        }
                        break;
                    default: out.append(c);
                }
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                return out.toString().trim();
            } else {
                out.append(c);
            }
        }
        return out.toString().trim();
    }

    private static class CacheEntry {
        final String value;
        final long expiresAt;

        CacheEntry(String value, long expiresAt) {
            this.value = value;
            this.expiresAt = expiresAt;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }
}
