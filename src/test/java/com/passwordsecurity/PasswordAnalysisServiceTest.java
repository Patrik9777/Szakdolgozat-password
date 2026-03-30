package com.passwordsecurity;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import com.passwordsecurity.repository.CommonPasswordRepository;
import com.passwordsecurity.service.PasswordAnalysisService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.mockito.Mockito.*;

@SpringBootTest
class PasswordAnalysisServiceTest {

    @Autowired
    private PasswordAnalysisService passwordAnalysisService;

    @MockBean
    private CommonPasswordRepository commonPasswordRepository;

    @Test
    void weakPasswordGetsLowScore() {
        when(commonPasswordRepository.findAll()).thenReturn(List.of());
        var result = passwordAnalysisService.analyzePassword("abc");
        assertTrue(result.score < 30);
        assertEquals("Gyenge", result.strength);
    }

    @Test
    void commonPasswordIsDetected() {
        var mock = new com.passwordsecurity.model.CommonPassword("password");
        when(commonPasswordRepository.findAll()).thenReturn(List.of(mock));
        var result = passwordAnalysisService.analyzePassword("password");
        assertEquals(true, result.details.get("isCommonPassword"));
    }

    @Test
    void strongerPasswordScoresHigher() {
        when(commonPasswordRepository.findAll()).thenReturn(List.of());
        var weak = passwordAnalysisService.analyzePassword("abc123");
        var strong = passwordAnalysisService.analyzePassword("Abc123!@#Xy");
        assertTrue(strong.score > weak.score);
    }
}
