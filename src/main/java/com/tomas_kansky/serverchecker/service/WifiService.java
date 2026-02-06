package com.tomas_kansky.serverchecker.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.util.List;

@Service
public class WifiService {

    @Value("${monitor.wifi.networks}")
    private List<String> homeNetworks;

    @Value("${monitor.ip.prefix}")
    private String homeIpPrefix;

    public boolean isHomeNetwork() {
        String currentSsid = getCurrentWifiSSID();

        System.out.println("Checking network...");
        System.out.println("Allowed Wi-Fi: " + homeNetworks);
        System.out.println("Detected Wi-Fi: " + currentSsid);

        if (homeNetworks.contains(currentSsid)) {
            return true;
        }

        String currentIp = getCurrentIpAddress();
        System.out.println("Detected IP: " + currentIp);

        return currentIp.startsWith(homeIpPrefix);
    }

    private String getCurrentWifiSSID() {
        try {
            ProcessBuilder builder = new ProcessBuilder("cmd.exe", "/c", "netsh wlan show interfaces");
            Process process = builder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("SSID") && line.contains(":")) {
                    return line.split(":", 2)[1].trim();
                }
            }
        } catch (Exception ignored) {
        }
        return "UNKNOWN";
    }

    private String getCurrentIpAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "0.0.0.0";
        }
    }
}