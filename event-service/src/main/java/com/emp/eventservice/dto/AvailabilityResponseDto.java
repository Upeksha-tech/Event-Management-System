package com.emp.eventservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AvailabilityResponseDto {
    private boolean available;
    private Integer availableSeats;
}
