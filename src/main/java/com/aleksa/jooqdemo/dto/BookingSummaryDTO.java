package com.aleksa.jooqdemo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookingSummaryDTO(
        Long bookingId,
        String customerName,
        String hotelName,
        String roomNumber,
        LocalDate checkIn,
        LocalDate checkOut,
        BigDecimal totalPrice,
        String status
) {}
