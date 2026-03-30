package com.passwordsecurity.service;

import org.springframework.stereotype.Service;
import java.math.BigInteger;

@Service
public class BruteForceSimulatorService {

    private static final long ATTEMPTS_PER_SECOND = 100_000_000L;

    public BruteForceSimulationResult simulateBruteForce(String password) {
        if (password == null || password.isEmpty()) {
            return new BruteForceSimulationResult(0, 0, 0, "0 másodperc", ATTEMPTS_PER_SECOND);
        }

        int charsetSize = estimateCharsetSize(password);
        int passwordLength = password.length();

        BigInteger totalCombinationsBig = BigInteger.valueOf(charsetSize).pow(passwordLength);
        BigInteger averageAttemptsBig = totalCombinationsBig.divide(BigInteger.valueOf(2));
        BigInteger secondsNeededBig = averageAttemptsBig.divide(BigInteger.valueOf(ATTEMPTS_PER_SECOND));

        long totalCombinations = toLongCap(totalCombinationsBig);
        long averageAttempts = toLongCap(averageAttemptsBig);
        long secondsNeeded = toLongCap(secondsNeededBig);
        String formattedTime = formatTime(secondsNeeded);

        return new BruteForceSimulationResult(
                totalCombinations,
                averageAttempts,
                secondsNeeded,
                formattedTime,
                ATTEMPTS_PER_SECOND
        );
    }

    private int estimateCharsetSize(String password) {
        int size = 0;
        boolean hasLower = false, hasUpper = false, hasDigit = false, hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isLowerCase(c)) hasLower = true;
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isDigit(c)) hasDigit = true;
            if (!Character.isLetterOrDigit(c)) hasSpecial = true;
        }

        if (hasLower) size += 26;
        if (hasUpper) size += 26;
        if (hasDigit) size += 10;
        if (hasSpecial) size += 32;

        return Math.max(size, 1);
    }

    private String formatTime(long seconds) {
        if (seconds == 0) return "Azonnal";
        if (seconds < 60) return seconds + " másodperc";
        if (seconds < 3600) return (seconds / 60) + " perc " + (seconds % 60) + " másodperc";
        if (seconds < 86400) return (seconds / 3600) + " óra " + ((seconds % 3600) / 60) + " perc";
        if (seconds < 31536000) return (seconds / 86400) + " nap";

        long years = seconds / 31536000;
        if (years < 1000) return years + " év";
        if (years < 1_000_000) return (years / 1000) + "K év";
        return (years / 1_000_000) + "M év";
    }

    private long toLongCap(BigInteger value) {
        if (value.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0) {
            return Long.MAX_VALUE;
        }
        return value.longValue();
    }

    public static class BruteForceSimulationResult {
        public long totalCombinations;
        public long averageAttempts;
        public long secondsNeeded;
        public String formattedTime;
        public long attemptsPerSecond;

        public BruteForceSimulationResult(long totalCombinations, long averageAttempts,
                                         long secondsNeeded, String formattedTime, long attemptsPerSecond) {
            this.totalCombinations = totalCombinations;
            this.averageAttempts = averageAttempts;
            this.secondsNeeded = secondsNeeded;
            this.formattedTime = formattedTime;
            this.attemptsPerSecond = attemptsPerSecond;
        }
    }
}
