package com.emp.eventservice.service;

import com.emp.eventservice.entity.Venue;
import java.util.List;

public interface VenueService {
    Venue createVenue(Venue venue);
    List<Venue> getAllVenues();
    Venue getVenueById(Long id);
    Venue updateVenue(Long id, Venue venue);
    void deleteVenue(Long id);
}
