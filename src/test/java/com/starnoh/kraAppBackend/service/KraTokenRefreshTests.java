package com.starnoh.kraAppBackend.service;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KraTokenRefreshTests {
    private static final String VALID = """
            {"access_token":"fresh","expires_in":3600}""";

    private static class StubAuth extends KraAuthService {
        String response;
        int requests;

        StubAuth() {
            super(null);
        }

        @Override
        String requestToken() throws IOException {
            requests++;
            if (response == null) {
                throw new IOException("Token endpoint unavailable");
            }
            return response;
        }
    }

    @Test
    void failedRefreshDoesNotReturnThePreviousToken() {
        StubAuth auth = new StubAuth();
        // The existing 60-second safety margin makes the next call refresh.
        auth.response = """
                {"access_token":"old","expires_in":30}""";
        assertEquals("old", auth.getAccessToken());
        auth.response = null;
        assertThrows(IllegalStateException.class, auth::getAccessToken);

        auth.response = VALID;
        assertEquals("fresh", auth.getAccessToken());
        assertEquals("fresh", auth.getAccessToken());
        assertEquals(3, auth.requests);
    }

    @Test
    void missingLifetimeDoesNotLeaveAPartialCacheEntry() {
        StubAuth auth = new StubAuth();
        auth.response = """
                {"access_token":"incomplete"}""";
        assertThrows(IllegalStateException.class, auth::getAccessToken);
        auth.response = VALID;
        assertEquals("fresh", auth.getAccessToken());
        assertEquals(2, auth.requests);
    }
}
