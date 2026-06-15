package com.emp.eventservice.service.impl;

import com.emp.eventservice.dto.AvailabilityResponseDto;
import com.emp.eventservice.dto.EventRequestDto;
import com.emp.eventservice.dto.EventResponseDto;
import com.emp.eventservice.entity.Event;
import com.emp.eventservice.entity.Venue;
import com.emp.eventservice.exception.ResourceNotFoundException;
import com.emp.eventservice.repository.EventRepository;
import com.emp.eventservice.repository.VenueRepository;
import com.emp.eventservice.service.EventService;
import com.emp.eventservice.service.NotificationClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventServiceImpl implements EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private NotificationClientService notificationClient;

    @Override
    public EventResponseDto createEvent(EventRequestDto requestDto) {
        Venue venue = venueRepository.findById(requestDto.getVenueId())
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found"));

        if (requestDto.getCapacity() > venue.getCapacity()) {
            throw new RuntimeException("Event capacity exceeds venue capacity");
        }

        List<Event> existingEvents = eventRepository.findByEventDateAndVenue_VenueId(requestDto.getEventDate(), venue.getVenueId());
        if (!existingEvents.isEmpty()) {
            throw new RuntimeException("Venue is already occupied on this date");
        }

        Event event = new Event();
        event.setEventName(requestDto.getEventName());
        event.setDescription(requestDto.getDescription());
        event.setEventDate(requestDto.getEventDate());
        event.setStartTime(requestDto.getStartTime());
        event.setEndTime(requestDto.getEndTime());
        event.setVenue(venue);
        event.setCapacity(requestDto.getCapacity());
        event.setAvailableSeats(requestDto.getCapacity());
        event.setStatus("ACTIVE");

        Event savedEvent = eventRepository.save(event);
        
        notificationClient.sendNotificationAsync("Event Created", "Event " + savedEvent.getEventName() + " created successfully.");
        
        return mapToDto(savedEvent);
    }

    @Override
    public List<EventResponseDto> getAllEvents() {
        return eventRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public EventResponseDto getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        return mapToDto(event);
    }

    @Override
    public EventResponseDto updateEvent(Long id, EventRequestDto requestDto) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        
        Venue venue = venueRepository.findById(requestDto.getVenueId())
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found"));

        if (requestDto.getCapacity() > venue.getCapacity()) {
            throw new RuntimeException("Event capacity exceeds venue capacity");
        }

        event.setEventName(requestDto.getEventName());
        event.setDescription(requestDto.getDescription());
        event.setEventDate(requestDto.getEventDate());
        event.setStartTime(requestDto.getStartTime());
        event.setEndTime(requestDto.getEndTime());
        event.setVenue(venue);
        event.setCapacity(requestDto.getCapacity());
        event.setAvailableSeats(requestDto.getCapacity()); 

        Event updatedEvent = eventRepository.save(event);
        notificationClient.sendNotificationAsync("Event Updated", "Event " + updatedEvent.getEventName() + " has been updated.");
        return mapToDto(updatedEvent);
    }

    @Override
    public void deleteEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        event.setStatus("CANCELLED");
        eventRepository.save(event);
        notificationClient.sendNotificationAsync("Event Cancelled", "Event " + event.getEventName() + " has been cancelled.");
    }

    @Override
    public AvailabilityResponseDto checkAvailability(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        
        boolean available = "ACTIVE".equals(event.getStatus()) && event.getAvailableSeats() > 0;
        return new AvailabilityResponseDto(available, event.getAvailableSeats());
    }

    @Override
    public void updateSeats(Long id, int seatsToChange) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        
        int newSeats = event.getAvailableSeats() + seatsToChange;
        if(newSeats < 0 || newSeats > event.getCapacity()) {
            throw new RuntimeException("Invalid seat capacity update.");
        }
        event.setAvailableSeats(newSeats);
        eventRepository.save(event);
    }

    private EventResponseDto mapToDto(Event event) {
        EventResponseDto dto = new EventResponseDto();
        dto.setEventId(event.getEventId());
        dto.setEventName(event.getEventName());
        dto.setDescription(event.getDescription());
        dto.setEventDate(event.getEventDate());
        dto.setStartTime(event.getStartTime());
        dto.setEndTime(event.getEndTime());
        dto.setVenueId(event.getVenue() != null ? event.getVenue().getVenueId() : null);
        dto.setVenueName(event.getVenue() != null ? event.getVenue().getVenueName() : null);
        dto.setCapacity(event.getCapacity());
        dto.setAvailableSeats(event.getAvailableSeats());
        dto.setStatus(event.getStatus());
        return dto;
    }
}
