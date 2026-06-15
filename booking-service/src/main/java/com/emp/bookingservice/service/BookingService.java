package com.emp.bookingservice.service;

import com.emp.bookingservice.model.Booking;
import com.emp.bookingservice.dto.BookingResponseDto;
import com.emp.bookingservice.dto.BookingStatsDto;
import java.util.List;

public interface BookingService {
    BookingResponseDto createBooking(Booking booking);
    BookingResponseDto payForBooking(Long bookingId);
    BookingResponseDto cancelBooking(Long bookingId);
    BookingResponseDto refundBooking(Long bookingId);
    List<BookingResponseDto> getOwnBookings(Long userId);
    List<BookingResponseDto> getAllBookings();
    BookingStatsDto getStats();
    Long getBookingOwnerId(Long bookingId);
    String generateReportCsv();
}
