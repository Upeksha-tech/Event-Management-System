package com.emp.eventservice.service;

import com.emp.eventservice.dto.AvailabilityResponseDto;
import com.emp.eventservice.dto.EventRequestDto;
import com.emp.eventservice.dto.EventResponseDto;
import java.util.List;

public interface EventService {
    EventResponseDto createEvent(EventRequestDto requestDto);
    List<EventResponseDto> getAllEvents();
    EventResponseDto getEventById(Long id);
    EventResponseDto updateEvent(Long id, EventRequestDto requestDto);
    void deleteEvent(Long id);
    AvailabilityResponseDto checkAvailability(Long id);
    void updateSeats(Long id, int seatsToChange);
}
