package com.emp.eventservice.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class EventResponseDto {
    private Long eventId;
    private String eventName;
    private String description;
    private LocalDate eventDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Long venueId;
    private String venueName;
    private Integer capacity;
    private Integer availableSeats;
    private String status;
}
