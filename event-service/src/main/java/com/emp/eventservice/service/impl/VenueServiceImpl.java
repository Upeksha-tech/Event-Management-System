package com.emp.eventservice.service.impl;

import com.emp.eventservice.entity.Venue;
import com.emp.eventservice.exception.ResourceNotFoundException;
import com.emp.eventservice.repository.VenueRepository;
import com.emp.eventservice.service.VenueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VenueServiceImpl implements VenueService {

    @Autowired
    private VenueRepository venueRepository;

    @Override
    public Venue createVenue(Venue venue) {
        venue.setAvailabilityStatus("AVAILABLE");
        return venueRepository.save(venue);
    }

    @Override
    public List<Venue> getAllVenues() {
        return venueRepository.findAll();
    }

    @Override
    public Venue getVenueById(Long id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found with id: " + id));
    }

    @Override
    public Venue updateVenue(Long id, Venue venue) {
        Venue existing = venueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found with id: " + id));
        existing.setVenueName(venue.getVenueName());
        existing.setAddress(venue.getAddress());
        existing.setCapacity(venue.getCapacity());
        existing.setAvailabilityStatus(venue.getAvailabilityStatus());
        return venueRepository.save(existing);
    }

    @Override
    public void deleteVenue(Long id) {
        venueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found with id: " + id));
        venueRepository.deleteById(id);
    }
}
