package com.tomas_kansky.serverchecker.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.boot.web.client.RestTemplateBuilder;
import java.time.Duration;

@Service
public class ServerCheckService {

    private final String serverUrl;
    private final RestTemplate restTemplate;

    public ServerCheckService(RestTemplateBuilder builder,
                              @Value("${monitor.server.url}") String serverUrl) {

        this.serverUrl = serverUrl;

        this.restTemplate = builder
                .connectTimeout(Duration.ofSeconds(3))
                .readTimeout(Duration.ofSeconds(3))
                .build();
    }

    public String checkServerStatus() {
        return restTemplate.getForObject(serverUrl, String.class);
    }
}