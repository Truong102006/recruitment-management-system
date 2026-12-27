package com.rms.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Helper HTTP client for JUnit 5 REST API integration tests against the running NestJS server.
 * Enable live API tests via: mvn test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api
 */
public final class RmsApiClient {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final String baseUrl;
    private final HttpClient client;
    private String csrfToken;

    public RmsApiClient() {
        this(System.getProperty("rms.api.baseUrl", "http://127.0.0.1:3000/api"));
    }

    public RmsApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        this.client = HttpClient.newBuilder()
                .cookieHandler(cookies)
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public static boolean isLiveApiEnabled() {
        return Boolean.parseBoolean(System.getProperty("rms.api.enabled", "false"));
    }

    public HttpResponse<String> get(String path) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }

    public HttpResponse<String> postJson(String path, Object payload) throws IOException, InterruptedException {
        String body = MAPPER.writeValueAsString(payload);
        HttpRequest.Builder b = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .header("Origin", "http://127.0.0.1:5173");
        if (csrfToken != null && !csrfToken.isBlank()) {
            b.header("X-CSRF-Token", csrfToken);
        }
        return client.send(b.POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    public JsonNode parseJson(String raw) throws IOException {
        return MAPPER.readTree(raw);
    }

    /** Retries when the in-memory login limiter (5/min per IP+email) answers 429. */
    public HttpResponse<String> postWithRateLimitRetry(String path, Object payload)
            throws IOException, InterruptedException {
        HttpResponse<String> res = postJson(path, payload);
        for (int attempt = 0; res.statusCode() == 429 && attempt < 4; attempt++) {
            sleepRetryAfter(res.body());
            res = postJson(path, payload);
        }
        return res;
    }

    public HttpResponse<String> loginWithRetry(String email, String password)
            throws IOException, InterruptedException {
        return postWithRateLimitRetry("/auth/login", Map.of("email", email, "password", password));
    }

    public static void sleepRetryAfter(String body) throws InterruptedException {
        java.util.regex.Matcher matcher =
                java.util.regex.Pattern.compile("(\\d+)\\s*seconds?").matcher(body == null ? "" : body);
        long seconds = 15;
        if (matcher.find()) {
            try {
                seconds = Long.parseLong(matcher.group(1));
            } catch (NumberFormatException ignored) {
                seconds = 15;
            }
        }
        Thread.sleep((seconds + 1) * 1000L);
    }

    public int login(String email, String password) throws IOException, InterruptedException {
        HttpResponse<String> res = postJson("/auth/login", Map.of("email", email, "password", password));
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            JsonNode node = parseJson(res.body());
            if (node.has("csrfToken")) {
                this.csrfToken = node.get("csrfToken").asText();
            }
        }
        return res.statusCode();
    }
}
