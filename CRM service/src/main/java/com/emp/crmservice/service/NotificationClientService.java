package com.emp.crmservice.service;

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

    public void sendNotificationAsync(Long userId, String subject, String message) {
        new Thread(() -> {
            try {
                Map<String, Object> payload = new HashMap<>();
                if (userId != null) {
                    payload.put("userId", userId);
                }
                payload.put("subject", subject);
                payload.put("message", message);
                restTemplate.postForEntity(notificationUrl, payload, String.class);
            } catch (Exception e) {
                System.out.println("Could not send notification: Notification Service is offline.");
            }
        }).start();
    }
}
