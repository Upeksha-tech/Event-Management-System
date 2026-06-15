package com.emp.crmservice.controller;

import com.emp.crmservice.dto.ReplyRequestDto;
import com.emp.crmservice.dto.RequestCreateDto;
import com.emp.crmservice.dto.RequestResponseDto;
import com.emp.crmservice.service.CrmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/crm")
@CrossOrigin(origins = "*")
public class CrmController {

    @Autowired
    private CrmService crmService;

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

    private void requireUser(String role) {
        validateRole(role);
        if (!"USER".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access Denied: Only USER can perform this action.");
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

    // ===== USER: Submit Inquiry =====
    @PostMapping("/inquiries")
    public ResponseEntity<RequestResponseDto> submitInquiry(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @RequestHeader(value = "X-User-Name", required = false) String name,
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestBody RequestCreateDto dto) {
        requireUser(role);
        Long customerId = parseUserId(userIdHeader);
        try {
            return new ResponseEntity<>(crmService.submitInquiry(customerId, name, email, dto), HttpStatus.CREATED);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // ===== USER: Submit Feedback =====
    @PostMapping("/feedback")
    public ResponseEntity<RequestResponseDto> submitFeedback(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @RequestHeader(value = "X-User-Name", required = false) String name,
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestBody RequestCreateDto dto) {
        requireUser(role);
        Long customerId = parseUserId(userIdHeader);
        try {
            return new ResponseEntity<>(crmService.submitFeedback(customerId, name, email, dto), HttpStatus.CREATED);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // ===== USER: Submit Complaint =====
    @PostMapping("/complaints")
    public ResponseEntity<RequestResponseDto> submitComplaint(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @RequestHeader(value = "X-User-Name", required = false) String name,
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestBody RequestCreateDto dto) {
        requireUser(role);
        Long customerId = parseUserId(userIdHeader);
        try {
            return new ResponseEntity<>(crmService.submitComplaint(customerId, name, email, dto), HttpStatus.CREATED);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // ===== USER: View Own Requests =====
    @GetMapping("/my-requests")
    public ResponseEntity<List<RequestResponseDto>> getOwnRequests(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader) {
        requireUser(role);
        Long customerId = parseUserId(userIdHeader);
        return ResponseEntity.ok(crmService.getOwnRequests(customerId));
    }

    // ===== ADMIN: View All Inquiries =====
    @GetMapping("/inquiries")
    public ResponseEntity<List<RequestResponseDto>> getAllInquiries(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader) {
        requireAdmin(role);
        parseUserId(userIdHeader);
        return ResponseEntity.ok(crmService.getAllInquiries());
    }

    // ===== ADMIN: Reply to Inquiry =====
    @PostMapping("/inquiries/{id}/reply")
    public ResponseEntity<RequestResponseDto> replyToInquiry(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @PathVariable Long id,
            @RequestBody ReplyRequestDto dto) {
        requireAdmin(role);
        parseUserId(userIdHeader);
        try {
            return ResponseEntity.ok(crmService.replyToInquiry(id, dto));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // ===== ADMIN: View All Feedback =====
    @GetMapping("/feedback")
    public ResponseEntity<List<RequestResponseDto>> getAllFeedback(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader) {
        requireAdmin(role);
        parseUserId(userIdHeader);
        return ResponseEntity.ok(crmService.getAllFeedback());
    }

    // ===== ADMIN: View All Complaints =====
    @GetMapping("/complaints")
    public ResponseEntity<List<RequestResponseDto>> getAllComplaints(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader) {
        requireAdmin(role);
        parseUserId(userIdHeader);
        return ResponseEntity.ok(crmService.getAllComplaints());
    }

    // ===== ADMIN: Resolve Complaint =====
    @PostMapping("/complaints/{id}/resolve")
    public ResponseEntity<RequestResponseDto> resolveComplaint(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @PathVariable Long id,
            @RequestBody ReplyRequestDto dto) {
        requireAdmin(role);
        parseUserId(userIdHeader);
        try {
            return ResponseEntity.ok(crmService.resolveComplaint(id, dto));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // ===== Health check — service runs independently =====
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "crm-service"));
    }
}
