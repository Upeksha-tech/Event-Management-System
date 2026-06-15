package com.emp.eventservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "logistics")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Logistics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long logisticsId;

    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    private String resourceName;
    private Integer quantity;
    private String assignedStaff;
    private String status; // PENDING, ASSIGNED, DELIVERED
}
