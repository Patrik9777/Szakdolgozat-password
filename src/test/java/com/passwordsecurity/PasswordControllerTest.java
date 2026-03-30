package com.passwordsecurity;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PasswordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void analyzeReturnsScoreAndStrength() throws Exception {
        String body = "{\"password\":\"Demo_123\"}";
        mockMvc.perform(post("/api/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").exists())
                .andExpect(jsonPath("$.strength").exists())
                .andExpect(jsonPath("$.details").exists())
                .andExpect(jsonPath("$.bruteForce").exists());
    }

    @Test
    void loginInfoReturnsDemoUser() throws Exception {
        mockMvc.perform(get("/api/login-info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("demo"))
                .andExpect(jsonPath("$.passwordLength").value(8))
                .andExpect(jsonPath("$.charsetHint").exists());
    }

    @Test
    void captchaStatusReturnsEnabledFlag() throws Exception {
        mockMvc.perform(get("/api/captcha/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").exists());
    }

    @Test
    void bruteForceStartRequiresCaptchaWhenEnabled() throws Exception {
        // If captcha is enabled, missing token should be rejected
        String body = "{\"captchaToken\":null}";
        mockMvc.perform(post("/api/bruteforce/start")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void commonPasswordsEndpointReturnsList() throws Exception {
        mockMvc.perform(get("/api/common-passwords"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").isNumber());
    }

    @Test
    void securityTipsEndpointReturnsList() throws Exception {
        mockMvc.perform(get("/api/security-tips"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").isNumber());
    }
}

