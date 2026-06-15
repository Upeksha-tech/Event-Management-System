package com.emp.eventservice.controller;

import com.emp.eventservice.entity.Venue;
import com.emp.eventservice.exception.UnauthorizedException;
import com.emp.eventservice.service.VenueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller (C) in MVC — handles venue-related HTTP requests.
 * Venue management is strictly an ADMIN function.
 */
@RestController
@RequestMapping("/api/venues")
@CrossOrigin(origins = "*")
public class VenueController {

    @Autowired
    private VenueService venueService;

    // ===== ADMIN ONLY: Create a Venue =====
    @PostMapping
    public ResponseEntity<Venue> createVenue(
            @RequestHeader("X-User-Role") String role,
            @RequestBody Venue venue) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Access Denied: Only ADMIN can manage venues.");
        }
        return new ResponseEntity<>(venueService.createVenue(venue), HttpStatus.CREATED);
    }

    // ===== ADMIN + USER: View all Venues =====
    @GetMapping
    public ResponseEntity<List<Venue>> getAllVenues(
            @RequestHeader("X-User-Role") String role) {
        if (role == null || role.isEmpty()) {
            throw new UnauthorizedException("Access Denied: Authentication required.");
        }
        return ResponseEntity.ok(venueService.getAllVenues());
    }

    // ===== ADMIN + USER: View a single Venue =====
    @GetMapping("/{id}")
    public ResponseEntity<Venue> getVenueById(
            @RequestHeader("X-User-Role") String role,
            @PathVariable Long id) {
        if (role == null || role.isEmpty()) {
            throw new UnauthorizedException("Access Denied: Authentication required.");
        }
        return ResponseEntity.ok(venueService.getVenueById(id));
    }

    // ===== ADMIN ONLY: Update a Venue =====
    @PutMapping("/{id}")
    public ResponseEntity<Venue> updateVenue(
            @RequestHeader("X-User-Role") String role,
            @PathVariable Long id,
            @RequestBody Venue venue) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Access Denied: Only ADMIN can update venues.");
        }
        return ResponseEntity.ok(venueService.updateVenue(id, venue));
    }

    // ===== ADMIN ONLY: Delete a Venue =====
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteVenue(
            @RequestHeader("X-User-Role") String role,
            @PathVariable Long id) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new UnauthorizedException("Access Denied: Only ADMIN can delete venues.");
        }
        venueService.deleteVenue(id);
        return ResponseEntity.ok(Map.of("message", "Venue deleted successfully."));
    }
}
