package com.emp.bookingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponseDto {
    private Long bookingId;
    private Long userId;
    private Long eventId;
    private String eventName;
    private LocalDate eventDate;
    private String venueName;
    private String paymentStatus;
    private LocalDateTime bookingDate;
}
