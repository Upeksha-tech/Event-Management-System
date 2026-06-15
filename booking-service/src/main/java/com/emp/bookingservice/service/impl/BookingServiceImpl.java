package com.emp.bookingservice.service.impl;

import com.emp.bookingservice.dto.BookingResponseDto;
import com.emp.bookingservice.dto.BookingStatsDto;
import com.emp.bookingservice.model.Booking;
import com.emp.bookingservice.repository.BookingRepository;
import com.emp.bookingservice.service.BookingService;
import com.emp.bookingservice.service.NotificationClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private NotificationClientService notificationClient;

    @Value("${event.service.url}")
    private String eventServiceUrl;

    private static final double TICKET_PRICE = 50.0;

    @Override
    public BookingResponseDto createBooking(Booking booking) {
        // 1. Verify availability in Event Service
        Map<String, Object> avail = checkEventAvailability(booking.getEventId());
        if (avail == null || Boolean.FALSE.equals(avail.get("available"))) {
            throw new RuntimeException("Event is fully booked or inactive.");
        }

        // 2. Setup Booking Entity
        booking.setPaymentStatus("PENDING");
        booking.setBookingDate(LocalDateTime.now());

        // 3. Update Seat Count in Event Service
        updateEventSeats(booking.getEventId(), -1);

        // 4. Save to Database
        Booking saved = bookingRepository.save(booking);

        // 5. Send Notification
        notificationClient.sendNotificationAsync(
                booking.getUserId(),
                "Booking Created",
                "Booking for Event ID " + booking.getEventId() + " created successfully. Booking ID: " + saved.getBookingId()
        );

        return mapToDto(saved);
    }

    @Override
    public BookingResponseDto payForBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found."));

        if ("PAID".equals(booking.getPaymentStatus())) {
            throw new RuntimeException("Booking is already paid.");
        }
        if ("CANCELLED".equals(booking.getPaymentStatus()) || "REFUNDED".equals(booking.getPaymentStatus())) {
            throw new RuntimeException("Cannot pay for a cancelled or refunded booking.");
        }

        booking.setPaymentStatus("PAID");
        Booking updated = bookingRepository.save(booking);

        notificationClient.sendNotificationAsync(
                booking.getUserId(),
                "Payment Received",
                "Payment of $" + TICKET_PRICE + " received for Booking ID: " + bookingId
        );

        return mapToDto(updated);
    }

    @Override
    public BookingResponseDto cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found."));

        if ("CANCELLED".equals(booking.getPaymentStatus())) {
            throw new RuntimeException("Booking is already cancelled.");
        }

        boolean wasPaid = "PAID".equals(booking.getPaymentStatus());

        booking.setPaymentStatus("CANCELLED");
        Booking updated = bookingRepository.save(booking);

        // Restore seat back to Event Service
        updateEventSeats(booking.getEventId(), 1);

        String msgText = "Booking ID " + bookingId + " has been cancelled.";
        if (wasPaid) {
            msgText += " A refund will need to be initiated by an administrator.";
        }

        notificationClient.sendNotificationAsync(booking.getUserId(), "Booking Cancelled", msgText);

        return mapToDto(updated);
    }

    @Override
    public BookingResponseDto refundBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found."));

        if (!"PAID".equals(booking.getPaymentStatus()) && !"CANCELLED".equals(booking.getPaymentStatus())) {
            throw new RuntimeException("Only paid or cancelled bookings can be refunded.");
        }
        if ("REFUNDED".equals(booking.getPaymentStatus())) {
            throw new RuntimeException("Booking has already been refunded.");
        }

        boolean wasAlreadyCancelled = "CANCELLED".equals(booking.getPaymentStatus());

        booking.setPaymentStatus("REFUNDED");
        Booking updated = bookingRepository.save(booking);

        // Restore seat if the booking wasn't already cancelled (which would have already restored it)
        if (!wasAlreadyCancelled) {
            updateEventSeats(booking.getEventId(), 1);
        }

        notificationClient.sendNotificationAsync(
                booking.getUserId(),
                "Refund Issued",
                "A refund of $" + TICKET_PRICE + " has been issued for Booking ID: " + bookingId
        );

        return mapToDto(updated);
    }

    @Override
    public List<BookingResponseDto> getOwnBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByBookingDateDesc(userId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingResponseDto> getAllBookings() {
        return bookingRepository.findAllByOrderByBookingDateDesc()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public BookingStatsDto getStats() {
        List<Booking> list = bookingRepository.findAll();
        long total = list.size();
        long pending = 0;
        long paid = 0;
        long cancelled = 0;
        long refunded = 0;

        for (Booking b : list) {
            switch (b.getPaymentStatus().toUpperCase()) {
                case "PENDING": pending++; break;
                case "PAID": paid++; break;
                case "CANCELLED": cancelled++; break;
                case "REFUNDED": refunded++; break;
            }
        }

        double revenue = paid * TICKET_PRICE;
        return new BookingStatsDto(total, revenue, pending, paid, cancelled, refunded);
    }

    @Override
    public Long getBookingOwnerId(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .map(Booking::getUserId)
                .orElseThrow(() -> new RuntimeException("Booking not found."));
    }

    @Override
    public String generateReportCsv() {
        BookingStatsDto stats = getStats();
        StringBuilder csv = new StringBuilder();
        csv.append("Booking Report - Generated ").append(LocalDateTime.now()).append("\n\n");
        csv.append("Metric,Value\n");
        csv.append("Total Bookings,").append(stats.getTotalBookings()).append("\n");
        csv.append("Total Revenue,$").append(String.format("%.2f", stats.getTotalRevenue())).append("\n");
        csv.append("Pending,").append(stats.getPendingCount()).append("\n");
        csv.append("Paid,").append(stats.getPaidCount()).append("\n");
        csv.append("Cancelled,").append(stats.getCancelledCount()).append("\n");
        csv.append("Refunded,").append(stats.getRefundedCount()).append("\n\n");
        csv.append("Booking ID,User ID,Event ID,Event Name,Payment Status,Booking Date,Amount\n");
        for (BookingResponseDto b : getAllBookings()) {
            csv.append(b.getBookingId()).append(",");
            csv.append(b.getUserId()).append(",");
            csv.append(b.getEventId()).append(",");
            csv.append(escapeCsv(b.getEventName())).append(",");
            csv.append(b.getPaymentStatus()).append(",");
            csv.append(b.getBookingDate()).append(",");
            csv.append("$50.00\n");
        }
        return csv.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // ============================================================
    // Helper Methods to communicate with Event Service
    // ============================================================

    private Map<String, Object> checkEventAvailability(Long eventId) {
        try {
            String url = eventServiceUrl + "/api/events/" + eventId + "/availability";
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            System.out.println("Could not contact event-service: " + e.getMessage());
            throw new RuntimeException("Event service is currently offline. Please try booking later.");
        }
    }

    private void updateEventSeats(Long eventId, int seatsToChange) {
        try {
            String url = eventServiceUrl + "/api/events/" + eventId + "/seats";
            Map<String, Integer> request = new HashMap<>();
            request.put("seatsToChange", seatsToChange);
            restTemplate.put(url, request);
        } catch (Exception e) {
            System.out.println("Could not update seats on event-service: " + e.getMessage());
            // In a robust system, we might queue this, but for this exercise we raise an exception
            throw new RuntimeException("Failed to update seat reservation. Event service is offline.");
        }
    }

    private Map<String, Object> fetchEventDetails(Long eventId) {
        try {
            String url = eventServiceUrl + "/api/events/" + eventId;
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-User-Role", "ADMIN"); // Access on behalf of system
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            return response.getBody();
        } catch (Exception e) {
            System.out.println("Failed to fetch event details: " + e.getMessage());
            return null; // Fallback to null; handled during mapping
        }
    }

    private BookingResponseDto mapToDto(Booking booking) {
        BookingResponseDto dto = new BookingResponseDto();
        dto.setBookingId(booking.getBookingId());
        dto.setUserId(booking.getUserId());
        dto.setEventId(booking.getEventId());
        dto.setPaymentStatus(booking.getPaymentStatus());
        dto.setBookingDate(booking.getBookingDate());

        // Fetch Event Details from Event Service
        Map<String, Object> eventDetails = fetchEventDetails(booking.getEventId());
        if (eventDetails != null) {
            dto.setEventName((String) eventDetails.get("eventName"));
            String dateStr = (String) eventDetails.get("eventDate");
            if (dateStr != null) {
                try {
                    dto.setEventDate(LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE));
                } catch (Exception e) {
                    dto.setEventDate(null);
                }
            }
            dto.setVenueName((String) eventDetails.get("venueName"));
        } else {
            // Fallback if Event Service is offline
            dto.setEventName("Event #" + booking.getEventId());
            dto.setVenueName("N/A (Event Service Offline)");
        }

        return dto;
    }
}
