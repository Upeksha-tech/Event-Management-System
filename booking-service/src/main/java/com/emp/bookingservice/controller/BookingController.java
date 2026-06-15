package com.emp.bookingservice.controller;

import com.emp.bookingservice.dto.BookingResponseDto;
import com.emp.bookingservice.dto.BookingStatsDto;
import com.emp.bookingservice.model.Booking;
import com.emp.bookingservice.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingService bookingService;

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

    private void requireOwnershipOrAdmin(String role, Long callerUserId, Long resourceUserId) {
        if ("ADMIN".equalsIgnoreCase(role)) {
            return;
        }
        if (!callerUserId.equals(resourceUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access Denied: You can only access your own bookings.");
        }
    }

    // ===== USER: Book an Event (ADMIN may book on behalf of any user) =====
    @PostMapping
    public ResponseEntity<BookingResponseDto> createBooking(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @RequestBody Booking booking) {
        validateRole(role);
        Long callerUserId = parseUserId(userIdHeader);
        if (!"ADMIN".equalsIgnoreCase(role)) {
            if (booking.getUserId() == null || !callerUserId.equals(booking.getUserId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access Denied: Users can only book for themselves.");
            }
        }
        try {
            return new ResponseEntity<>(bookingService.createBooking(booking), HttpStatus.CREATED);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // ===== USER: Pay own booking | ADMIN: Manage payments =====
    @PostMapping("/{id}/pay")
    public ResponseEntity<BookingResponseDto> payForBooking(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @PathVariable Long id) {
        validateRole(role);
        Long callerUserId = parseUserId(userIdHeader);
        requireOwnershipOrAdmin(role, callerUserId, bookingService.getBookingOwnerId(id));
        try {
            return ResponseEntity.ok(bookingService.payForBooking(id));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // ===== USER: Cancel own booking | ADMIN: Cancel any booking =====
    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponseDto> cancelBooking(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @PathVariable Long id) {
        validateRole(role);
        Long callerUserId = parseUserId(userIdHeader);
        requireOwnershipOrAdmin(role, callerUserId, bookingService.getBookingOwnerId(id));
        try {
            return ResponseEntity.ok(bookingService.cancelBooking(id));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // ===== ADMIN ONLY: Issue Refund =====
    @PostMapping("/{id}/refund")
    public ResponseEntity<BookingResponseDto> refundBooking(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @PathVariable Long id) {
        requireAdmin(role);
        parseUserId(userIdHeader);
        try {
            return ResponseEntity.ok(bookingService.refundBooking(id));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    // ===== USER: View own bookings =====
    @GetMapping("/my-bookings")
    public ResponseEntity<List<BookingResponseDto>> getOwnBookings(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @RequestParam("userId") Long userId) {
        validateRole(role);
        Long callerUserId = parseUserId(userIdHeader);
        requireOwnershipOrAdmin(role, callerUserId, userId);
        return ResponseEntity.ok(bookingService.getOwnBookings(userId));
    }

    // ===== ADMIN ONLY: Manage All Bookings =====
    @GetMapping
    public ResponseEntity<List<BookingResponseDto>> getAllBookings(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader) {
        requireAdmin(role);
        parseUserId(userIdHeader);
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    // ===== ADMIN ONLY: View Booking Statistics and Revenue =====
    @GetMapping("/stats")
    public ResponseEntity<BookingStatsDto> getStats(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader) {
        requireAdmin(role);
        parseUserId(userIdHeader);
        return ResponseEntity.ok(bookingService.getStats());
    }

    // ===== ADMIN ONLY: Generate Reports (CSV export) =====
    @GetMapping("/reports")
    public ResponseEntity<byte[]> exportReport(
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader) {
        requireAdmin(role);
        parseUserId(userIdHeader);
        String csv = bookingService.generateReportCsv();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "booking-report.csv");
        return new ResponseEntity<>(csv.getBytes(), headers, HttpStatus.OK);
    }
}
