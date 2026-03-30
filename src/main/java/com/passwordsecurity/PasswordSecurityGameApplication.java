package com.passwordsecurity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.awt.Desktop;
import java.net.URI;

@SpringBootApplication
public class PasswordSecurityGameApplication {

    public static void main(String[] args) {
        SpringApplication.run(PasswordSecurityGameApplication.class, args);
    }
}

@Component
class BrowserLauncher {
    
    @EventListener(ApplicationReadyEvent.class)
    public void launchBrowser() {
        try {
            String url = "http://localhost:8080";
            
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
                System.out.println("✓ Böngésző megnyitva: " + url);
            } else {
                System.out.println("Link : " + url);
            }
        } catch (Exception e) {
            System.out.println(" Böngésző megnyitási hiba: " + e.getMessage());
            System.out.println("  Link : http://localhost:8080");
        }
    }
}
