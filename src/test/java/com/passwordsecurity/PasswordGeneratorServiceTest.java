package com.passwordsecurity;

import static org.junit.jupiter.api.Assertions.*;

import com.passwordsecurity.service.PasswordGeneratorService;
import org.junit.jupiter.api.Test;

class PasswordGeneratorServiceTest {

    private final PasswordGeneratorService generator = new PasswordGeneratorService();

    @Test
    void generatesCorrectLength() {
        String pwd = generator.generatePassword(12, true, true, true, true);
        assertEquals(12, pwd.length());
    }

    @Test
    void respectsCharacterTypes() {
        String pwd = generator.generatePassword(16, true, false, false, false);
        assertTrue(pwd.chars().allMatch(c -> c >= 'a' && c <= 'z'));
    }

    @Test
    void includesDigitsWhenEnabled() {
        String pwd = generator.generatePassword(16, false, false, true, false);
        assertTrue(pwd.chars().anyMatch(c -> c >= '0' && c <= '9'));
    }
}
