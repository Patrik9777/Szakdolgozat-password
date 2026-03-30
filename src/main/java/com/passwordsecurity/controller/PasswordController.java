package com.passwordsecurity.controller;

import com.passwordsecurity.service.*;
import com.passwordsecurity.repository.CommonPasswordRepository;
import com.passwordsecurity.repository.SecurityTipRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PasswordController {

    @Autowired
    private CommonPasswordRepository commonPasswordRepository;

    @Autowired
    private SecurityTipRepository securityTipRepository;

    @Autowired
    private PasswordAnalysisService passwordAnalysisService;

    @Autowired
    private BruteForceSimulatorService bruteForceSimulatorService;

    @Autowired
    private CaptchaService captchaService;

    @Autowired
    private PasswordGeneratorService passwordGeneratorService;

    @Autowired
    private LoginSimulationService loginSimulationService;

    @Autowired
    private BruteForceSessionService bruteForceSessionService;

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzePassword(@RequestBody Map<String, String> request) {
        String password = request.get("password");

        if (password == null || password.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Jelszo szukseges"));
        }

        PasswordAnalysisService.PasswordAnalysisResult analysis = passwordAnalysisService.analyzePassword(password);
        BruteForceSimulatorService.BruteForceSimulationResult bruteForce = bruteForceSimulatorService.simulateBruteForce(password);

        Map<String, Object> response = new HashMap<>();
        response.put("score", analysis.score);
        response.put("strength", analysis.strength);
        response.put("color", analysis.color);
        response.put("details", analysis.details);
        response.put("bruteForce", Map.of(
                "totalCombinations", bruteForce.totalCombinations,
                "averageAttempts", bruteForce.averageAttempts,
                "secondsNeeded", bruteForce.secondsNeeded,
                "formattedTime", bruteForce.formattedTime,
                "attemptsPerSecond", bruteForce.attemptsPerSecond
        ));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/captcha/status")
    public ResponseEntity<?> captchaStatus() {
        return ResponseEntity.ok(Map.of("enabled", captchaService.isRecaptchaEnabled()));
    }

    @GetMapping("/login-info")
    public ResponseEntity<?> loginInfo() {
        return ResponseEntity.ok(Map.of(
                "username", loginSimulationService.getDemoUsername(),
                "passwordLength", loginSimulationService.getDemoPasswordLength(),
                "charsetHint", loginSimulationService.getCharsetHint()
        ));
    }

    @PostMapping("/login-simulate")
    public ResponseEntity<?> loginSimulate(@RequestBody Map<String, String> request, HttpServletRequest httpRequest) {
        String username = request.get("username");
        String password = request.get("password");
        String captchaToken = request.get("captchaToken");

        if (username == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Felhasznalonev es jelszo szukseges"));
        }

        boolean captchaOk = captchaService.verifyRecaptcha(captchaToken, httpRequest.getRemoteAddr());
        if (!captchaOk) {
            return ResponseEntity.status(403).body(Map.of("error", "CAPTCHA szukseges", "captchaRequired", true));
        }

        LoginSimulationService.LoginResult result = loginSimulationService.attempt(username, password);
        return ResponseEntity.ok(Map.of("success", result.success, "attempts", result.attempts));
    }

    @PostMapping("/bruteforce/start")
    public ResponseEntity<?> bruteForceStart(@RequestBody Map<String, String> request, HttpServletRequest httpRequest) {
        String captchaToken = request.get("captchaToken");

        boolean captchaOk = captchaService.verifyRecaptcha(captchaToken, httpRequest.getRemoteAddr());
        if (!captchaOk) {
            return ResponseEntity.status(403).body(Map.of("error", "CAPTCHA szukseges", "captchaRequired", true));
        }

        String sessionId = bruteForceSessionService.createSession();
        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "expiresIn", bruteForceSessionService.getTtlSeconds()
        ));
    }

    @PostMapping("/bruteforce/attempt")
    public ResponseEntity<?> bruteForceAttempt(@RequestBody Map<String, String> request) {
        String sessionId = request.get("sessionId");
        String username = request.get("username");
        String password = request.get("password");

        if (!bruteForceSessionService.isValid(sessionId)) {
            return ResponseEntity.status(403).body(Map.of("error", "Lejart vagy ervenytelen session"));
        }

        if (username == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Felhasznalonev es jelszo szukseges"));
        }

        LoginSimulationService.LoginResult result = loginSimulationService.attempt(username, password);
        return ResponseEntity.ok(Map.of("success", result.success, "attempts", result.attempts));
    }

    @PostMapping("/generate-password")
    public ResponseEntity<?> generatePassword(@RequestBody Map<String, Object> request) {
        Integer length = (Integer) request.getOrDefault("length", 16);
        Boolean includeLower = (Boolean) request.getOrDefault("includeLower", true);
        Boolean includeUpper = (Boolean) request.getOrDefault("includeUpper", true);
        Boolean includeDigits = (Boolean) request.getOrDefault("includeDigits", true);
        Boolean includeSpecial = (Boolean) request.getOrDefault("includeSpecial", true);

        String password = passwordGeneratorService.generatePassword(
                length, includeLower, includeUpper, includeDigits, includeSpecial
        );

        return ResponseEntity.ok(Map.of("password", password));
    }

    @GetMapping("/common-passwords")
    public ResponseEntity<?> getCommonPasswords() {
        var passwords = commonPasswordRepository.findAll()
                .stream()
                .map(p -> p.getPasswordValue())
                .toList();

        return ResponseEntity.ok(Map.of(
                "title", "A leggyakoribb feltort jelszavak",
                "description", "Ezeket a jelszavakat keruld el minden aron!",
                "passwords", passwords
        ));
    }

    @GetMapping("/security-tips")
    public ResponseEntity<?> getSecurityTips() {
        var tips = securityTipRepository.findAll()
                .stream()
                .map(t -> Map.of(
                        "title", t.getTitle(),
                        "description", t.getDescription()
                ))
                .toList();

        return ResponseEntity.ok(Map.of("tips", tips));
    }
}


