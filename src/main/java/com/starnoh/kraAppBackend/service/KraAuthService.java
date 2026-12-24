package com.starnoh.kraAppBackend.service;

import com.starnoh.kraAppBackend.config.KraConfig;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import org.json.JSONException;

import java.io.IOException;
import java.time.Instant;
import java.util.Base64;

@Service
public class KraAuthService {

    private final KraConfig kraConfig;

    public KraAuthService(KraConfig kraConfig){
        this.kraConfig = kraConfig;
    }

    private String accessToken;
    private Instant expiryTime;

    public synchronized String getAccessToken() {
        if (accessToken != null && Instant.now().isBefore(expiryTime)) {
            return accessToken;
        }

        try {
            JSONObject response = new JSONObject(requestToken());
            String token = response.getString("access_token");
            long lifetime = response.getLong("expires_in");
            if (token.isBlank() || lifetime <= 0) {
                throw new IllegalStateException("Invalid KRA token response");
            }

            // Publish the pair only after both fields have been validated.
            Instant refreshAt = Instant.now().plusSeconds(lifetime - 60);
            expiryTime = refreshAt;
            accessToken = token;
            return token;
        } catch (IOException | JSONException | java.time.DateTimeException | ArithmeticException e) {
            // A parsing exception may include the token response.
            throw new IllegalStateException("Failed to generate KRA access token");
        }
    }

    String requestToken() throws IOException, JSONException {
        OkHttpClient client = new OkHttpClient();

        String consumerKey = kraConfig.getConsumerKey();
        String consumerSecret = kraConfig.getConsumerSecret();

        if (consumerKey == null || consumerKey.isEmpty() ||
                consumerSecret == null || consumerSecret.isEmpty()) {
            throw new JSONException("Auth credentials not provided");
        }

        String credentials = consumerKey + ":" + consumerSecret;
        String encoded = Base64.getEncoder().encodeToString(credentials.getBytes());

        Request request = new Request.Builder()
                .url("https://sbx.kra.go.ke/v1/token/generate?grant_type=client_credentials")
                .header("Authorization", "Basic " + encoded)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("KRA token request failed");
            }
            return response.body().string();
        }
    }
}
