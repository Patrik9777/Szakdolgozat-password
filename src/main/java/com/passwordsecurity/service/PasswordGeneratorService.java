package com.passwordsecurity.service;

import org.springframework.stereotype.Service;
import java.security.SecureRandom;

@Service
public class PasswordGeneratorService {

    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "!@#$%^&*()_+-=[]{}|;:,.<>?";

    private final SecureRandom random = new SecureRandom();

    public String generatePassword(int length, boolean includeLower, boolean includeUpper,
                                   boolean includeDigits, boolean includeSpecial) {
        if (length < 8) length = 8;
        if (length > 128) length = 128;

        StringBuilder charset = new StringBuilder();
        if (includeLower) charset.append(LOWERCASE);
        if (includeUpper) charset.append(UPPERCASE);
        if (includeDigits) charset.append(DIGITS);
        if (includeSpecial) charset.append(SPECIAL);

        if (charset.length() == 0) {
            charset.append(LOWERCASE).append(UPPERCASE).append(DIGITS);
        }

        StringBuilder password = new StringBuilder();
        for (int i = 0; i < length; i++) {
            password.append(charset.charAt(random.nextInt(charset.length())));
        }

        return password.toString();
    }

    public String generateStrongPassword(int length) {
        return generatePassword(length, true, true, true, true);
    }

    public String generateStrongPassword() {
        return generateStrongPassword(16);
    }
}
