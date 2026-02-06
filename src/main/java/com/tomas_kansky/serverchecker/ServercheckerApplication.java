package com.tomas_kansky.serverchecker;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tomas_kansky.serverchecker.service.ServerCheckService;
import com.tomas_kansky.serverchecker.service.WifiService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.swing.*;
import java.awt.*;

@SpringBootApplication
@RequiredArgsConstructor
public class ServercheckerApplication implements CommandLineRunner {

    private final WifiService wifiService;
    private final ServerCheckService serverCheckService;
    private final ObjectMapper objectMapper;

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ServercheckerApplication.class);
        app.setHeadless(false);
        app.run(args);
    }

    @Override
    public void run(String... args) {
        System.out.println("--- Connection check ---");

        if (!wifiService.isHomeNetwork()) {
            System.out.println("Not in home network. Exiting.");
            System.exit(0);
        }

        try {
            System.out.println("Checking server connection...");
            String jsonResponse = serverCheckService.checkServerStatus();

            JsonNode root = objectMapper.readTree(jsonResponse);
            String uptime = root.path("uptimeFormatted").asText();

            String title = "Server Monitor ✅";
            String message = "Server is running correctly.\nUptime: " + uptime;

            displayModernNotification(title, message, TrayIcon.MessageType.INFO);

        } catch (Exception e) {
            String errorMsg = "Server is down! ❌\nError: " + e.getMessage();
            System.err.println(errorMsg);

            displayModernNotification("Server ERROR ⚠️", errorMsg, TrayIcon.MessageType.ERROR);
        }

        try { Thread.sleep(5000); } catch (InterruptedException e) {}
        System.exit(0);
    }

    private void displayModernNotification(String title, String message, TrayIcon.MessageType type) {
        if (!SystemTray.isSupported()) {
            JOptionPane.showMessageDialog(null, message, title, JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            SystemTray tray = SystemTray.getSystemTray();
            Image image = Toolkit.getDefaultToolkit().createImage(new byte[0]);
            TrayIcon trayIcon = new TrayIcon(image, "Server Monitor");
            trayIcon.setImageAutoSize(true);
            tray.add(trayIcon);

            trayIcon.displayMessage(title, message, type);

        } catch (AWTException e) {
            System.err.println("Cannot display notification");
        }
    }
}