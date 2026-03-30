package com.passwordsecurity.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class LoginSimulationService {

    private final String demoUsername = "demo";
    private final String demoPassword = "ab1";
    private final AtomicInteger attempts = new AtomicInteger(0);

    public LoginResult attempt(String username, String password) {
        int attemptCount = attempts.incrementAndGet();
        boolean success = demoUsername.equals(username) && demoPassword.equals(password);
        if (success) {
            attempts.set(0);
        }
        return new LoginResult(success, attemptCount);
    }

    public void resetAttempts() {
        attempts.set(0);
    }

    public String getDemoUsername() {
        return demoUsername;
    }

    public int getDemoPasswordLength() {
        return demoPassword.length();
    }

    public String getCharsetHint() {
        return "kisbetuk + szamok";
    }

    public static class LoginResult {
        public boolean success;
        public int attempts;

        public LoginResult(boolean success, int attempts) {
            this.success = success;
            this.attempts = attempts;
        }
    }
}




