package com.emp.eventservice.controller;

import com.emp.eventservice.dto.AvailabilityResponseDto;
import com.emp.eventservice.dto.EventRequestDto;
import com.emp.eventservice.dto.EventResponseDto;
import com.emp.eventservice.exception.UnauthorizedException;
import com.emp.eventservice.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller (C) in MVC — handles incoming HTTP requests,
 * delegates to the Service layer, and returns responses to the View.
 *
 * RBAC is enforced via the X-User-Role request header.
 * The User Management Service passes this header after authentication.
 * Admins can write; Users can only read.
 */
@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "*")
public class EventController {

    @Autowired
    private EventService eventService;

    // ===== ADMIN ONLY: Create an Event =====
    @PostMapping
    public ResponseEntity<EventResponseDto> createEvent(
            @RequestHeader("X-User-Role") String role,
            @RequestBody EventRequestDto requestDto) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Access Denied: Only ADMIN can create events.");
        }
        return new ResponseEntity<>(eventService.createEvent(requestDto), HttpStatus.CREATED);
    }

    // ===== ADMIN + USER: View all Events =====
    @GetMapping
    public ResponseEntity<List<EventResponseDto>> getAllEvents(
            @RequestHeader("X-User-Role") String role) {
        if (role == null || role.isEmpty()) {
            throw new UnauthorizedException("Access Denied: Authentication required.");
        }
        return ResponseEntity.ok(eventService.getAllEvents());
    }

    // ===== ADMIN + USER: View a single Event =====
    @GetMapping("/{id}")
    public ResponseEntity<EventResponseDto> getEventById(
            @RequestHeader("X-User-Role") String role,
            @PathVariable Long id) {
        if (role == null || role.isEmpty()) {
            throw new UnauthorizedException("Access Denied: Authentication required.");
        }
        return ResponseEntity.ok(eventService.getEventById(id));
    }

    // ===== ADMIN ONLY: Update an Event =====
    @PutMapping("/{id}")
    public ResponseEntity<EventResponseDto> updateEvent(
            @RequestHeader("X-User-Role") String role,
            @PathVariable Long id,
            @RequestBody EventRequestDto requestDto) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Access Denied: Only ADMIN can update events.");
        }
        return ResponseEntity.ok(eventService.updateEvent(id, requestDto));
    }

    // ===== ADMIN ONLY: Cancel/Delete an Event =====
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteEvent(
            @RequestHeader("X-User-Role") String role,
            @PathVariable Long id) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Access Denied: Only ADMIN can cancel events.");
        }
        eventService.deleteEvent(id);
        return ResponseEntity.ok(Map.of("message", "Event cancelled successfully."));
    }

    // ===== Service-to-Service (Booking Service): Check Availability =====
    @GetMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponseDto> checkAvailability(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.checkAvailability(id));
    }

    // ===== Service-to-Service (Booking Service): Update Seat Count =====
    // seatsToChange = -1 (book a seat), +1 (cancel a booking)
    @PutMapping("/{id}/seats")
    public ResponseEntity<Map<String, String>> updateSeats(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        eventService.updateSeats(id, body.get("seatsToChange"));
        return ResponseEntity.ok(Map.of("message", "Seat count updated successfully."));
    }
}
