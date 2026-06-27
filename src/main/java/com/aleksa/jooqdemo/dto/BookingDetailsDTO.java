package com.aleksa.jooqdemo.dto;

import java.math.BigDecimal;

public record BookingDetailsDTO(
        String hotelName,
        String checkInFormatted,
        Integer nights,
        BigDecimal totalPrice
) {}
