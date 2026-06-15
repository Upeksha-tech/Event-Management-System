package com.emp.bookingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingStatsDto {
    private long totalBookings;
    private double totalRevenue;
    private long pendingCount;
    private long paidCount;
    private long cancelledCount;
    private long refundedCount;
}
