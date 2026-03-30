package com.passwordsecurity.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import com.passwordsecurity.repository.CommonPasswordRepository;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class PasswordAnalysisService {

    private static final Set<String> COMMON_PASSWORDS_FALLBACK = new HashSet<>(Arrays.asList(
            "password", "123456", "12345678", "qwerty", "abc123", "monkey", "1234567",
            "letmein", "trustno1", "dragon", "baseball", "111111", "iloveyou", "master",
            "sunshine", "ashley", "bailey", "passw0rd", "shadow", "123123", "654321",
            "superman", "qazwsx", "michael", "football", "admin", "root", "toor",
            "pass", "login", "welcome", "hello", "test", "user", "guest", "info",
            "password123", "admin123", "root123", "test123", "user123", "pass123"
    ));

    @Autowired
    private CommonPasswordRepository commonPasswordRepository;

    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>?/`~]");

    public PasswordAnalysisResult analyzePassword(String password) {
        if (password == null || password.isEmpty()) {
            return new PasswordAnalysisResult(0, "GYENGE", "#FF4444", new HashMap<>());
        }

        Map<String, Object> details = new HashMap<>();
        int score = 0;

        int lengthScore = calculateLengthScore(password.length());
        score += lengthScore;
        details.put("length", password.length());
        details.put("lengthScore", lengthScore);

        int uppercaseScore = UPPERCASE_PATTERN.matcher(password).find() ? 10 : 0;
        score += uppercaseScore;
        details.put("hasUppercase", uppercaseScore > 0);

        int lowercaseScore = LOWERCASE_PATTERN.matcher(password).find() ? 10 : 0;
        score += lowercaseScore;
        details.put("hasLowercase", lowercaseScore > 0);

        int digitScore = DIGIT_PATTERN.matcher(password).find() ? 10 : 0;
        score += digitScore;
        details.put("hasDigits", digitScore > 0);

        int specialScore = SPECIAL_CHAR_PATTERN.matcher(password).find() ? 20 : 0;
        score += specialScore;
        details.put("hasSpecialChars", specialScore > 0);

        boolean isCommon = isCommonPassword(password);
        if (isCommon) {
            score -= 25;
        }
        details.put("isCommonPassword", isCommon);

        boolean hasRepeating = hasRepeatingChars(password);
        if (hasRepeating) {
            score -= 5;
        }
        details.put("hasRepeatingChars", hasRepeating);

        boolean hasSequential = hasSequentialChars(password);
        if (hasSequential) {
            score -= 5;
        }
        details.put("hasSequentialChars", hasSequential);

        score = Math.max(0, Math.min(100, score));

        String strength;
        String color;
        if (score < 40) {
            strength = "GYENGE";
            color = "#FF4444";
        } else if (score < 70) {
            strength = "KÖZEPES";
            color = "#FFB84D";
        } else {
            strength = "ERŐS";
            color = "#4CAF50";
        }

        return new PasswordAnalysisResult(score, strength, color, details);
    }

    private int calculateLengthScore(int length) {
        if (length < 6) return 0;
        if (length < 8) return 15;
        if (length < 12) return 30;
        if (length < 16) return 45;
        return 60;
    }

    private boolean isCommonPassword(String password) {
        String lowerPassword = password.toLowerCase();
        List<String> commonList = commonPasswordRepository.findAll()
                .stream()
                .map(p -> p.getPasswordValue())
                .toList();

        Set<String> source = commonList.isEmpty()
                ? COMMON_PASSWORDS_FALLBACK
                : new HashSet<>(commonList);

        return source.stream()
                .anyMatch(common -> lowerPassword.equals(common));
    }

    private boolean hasRepeatingChars(String password) {
        for (int i = 0; i < password.length() - 2; i++) {
            if (password.charAt(i) == password.charAt(i + 1) &&
                password.charAt(i) == password.charAt(i + 2)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasSequentialChars(String password) {
        for (int i = 0; i < password.length() - 2; i++) {
            char c1 = password.charAt(i);
            char c2 = password.charAt(i + 1);
            char c3 = password.charAt(i + 2);

            if ((c2 == c1 + 1 && c3 == c2 + 1) || (c2 == c1 - 1 && c3 == c2 - 1)) {
                return true;
            }
        }
        return false;
    }

    public static class PasswordAnalysisResult {
        public int score;
        public String strength;
        public String color;
        public Map<String, Object> details;

        public PasswordAnalysisResult(int score, String strength, String color, Map<String, Object> details) {
            this.score = score;
            this.strength = strength;
            this.color = color;
            this.details = details;
        }
    }
}