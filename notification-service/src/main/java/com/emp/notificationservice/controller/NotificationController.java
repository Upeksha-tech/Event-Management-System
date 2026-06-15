package com.emp.notificationservice.controller;

import com.emp.notificationservice.model.Notification;
import com.emp.notificationservice.view.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationRepository notificationRepository;

    private void validateRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Access Denied: Authentication required.");
        }
    }

    private void requireAdmin(String role) {
        validateRole(role);
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access Denied: Only ADMIN can perform this action.");
        }
    }

    private Long parseUserId(String userIdHeader) {
        if (userIdHeader == null || userIdHeader.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Access Denied: X-User-Id header required.");
        }
        try {
            return Long.parseLong(userIdHeader.trim());
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid X-User-Id header.");
        }
    }

    @PostMapping
    public ResponseEntity<Notification> createNotification(@RequestBody Map<String, Object> body) {
        Notification notification = new Notification();
        if (body.get("userId") != null) {
            notification.setUserId(Long.valueOf(body.get("userId").toString()));
        }
        notification.setSubject((String) body.get("subject"));
        notification.setMessage((String) body.get("message"));
        notification.setCreatedAt(LocalDateTime.now());
        if (notification.getSubject() == null || notification.getMessage() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Subject and message are required.");
        }
        return new ResponseEntity<>(notificationRepository.save(notification), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Notification>> getNotifications(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader) {
        validateRole(role);
        Long callerUserId = parseUserId(userIdHeader);
        if ("ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.ok(notificationRepository.findAllByOrderByCreatedAtDesc());
        }
        return ResponseEntity.ok(notificationRepository.findByUserIdOrderByCreatedAtDesc(callerUserId));
    }
}
