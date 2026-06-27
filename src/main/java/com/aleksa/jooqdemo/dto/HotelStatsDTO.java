package com.aleksa.jooqdemo.dto;

import java.math.BigDecimal;

public record HotelStatsDTO(
        Long hotelId,
        String hotelName,
        Integer roomCount,
        Integer bookingCount,
        BigDecimal revenue
) {
}
