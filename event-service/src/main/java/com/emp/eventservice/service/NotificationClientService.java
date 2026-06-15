package com.emp.eventservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Service
public class NotificationClientService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${notification.service.url}")
    private String notificationUrl;

    public void sendNotificationAsync(String subject, String message) {
        new Thread(() -> {
            try {
                Map<String, String> payload = new HashMap<>();
                payload.put("subject", subject);
                payload.put("message", message);
                // Fire and forget to Notification Service
                restTemplate.postForEntity(notificationUrl, payload, String.class);
            } catch (Exception e) {
                // Since Notification Service isn't built yet, catch and log the error
                System.out.println("Could not send notification: Notification Service is offline.");
            }
        }).start();
    }
}
