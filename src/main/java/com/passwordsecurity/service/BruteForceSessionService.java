package com.passwordsecurity.service;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BruteForceSessionService {

    private static final long SESSION_TTL_SECONDS = 600;
    private final Map<String, Instant> sessions = new ConcurrentHashMap<>();

    public String createSession() {
        String id = UUID.randomUUID().toString();
        sessions.put(id, Instant.now());
        return id;
    }

    public boolean isValid(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return false;
        }
        Instant created = sessions.get(sessionId);
        if (created == null) {
            return false;
        }
        if (Instant.now().isAfter(created.plusSeconds(SESSION_TTL_SECONDS))) {
            sessions.remove(sessionId);
            return false;
        }
        return true;
    }

    public long getTtlSeconds() {
        return SESSION_TTL_SECONDS;
    }
}
