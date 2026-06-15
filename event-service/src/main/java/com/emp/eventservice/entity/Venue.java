package com.emp.eventservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "venues")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Venue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long venueId;
    
    private String venueName;
    private String address;
    private Integer capacity;
    private String availabilityStatus; // e.g., AVAILABLE, OCCUPIED, MAINTENANCE
}
