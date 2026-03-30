package com.passwordsecurity.service;

import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
public class CaptchaService {

    private static final String VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final Gson GSON = new Gson();

    @Value("${recaptcha.secret:}")
    private String recaptchaSecret;

    @Value("${recaptcha.enabled:true}")
    private boolean recaptchaEnabled;

    public boolean verifyRecaptcha(String token, String remoteIp) {
        if (!recaptchaEnabled) {
            return true;
        }
        if (token == null || token.isBlank()) {
            return false;
        }

        try {
            Map<String, String> form = new HashMap<>();
            form.put("secret", recaptchaSecret);
            form.put("response", token);
            if (remoteIp != null && !remoteIp.isBlank()) {
                form.put("remoteip", remoteIp);
            }

            String body = toFormUrlEncoded(form);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(VERIFY_URL))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
            Map<?, ?> parsed = GSON.fromJson(response.body(), Map.class);
            Object success = parsed.get("success");
            return Boolean.TRUE.equals(success);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isRecaptchaEnabled() {
        return recaptchaEnabled;
    }

    private String toFormUrlEncoded(Map<String, String> form) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : form.entrySet()) {
            if (sb.length() > 0) sb.append('&');
            sb.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
            sb.append('=');
            sb.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        }
        return sb.toString();
    }
}
