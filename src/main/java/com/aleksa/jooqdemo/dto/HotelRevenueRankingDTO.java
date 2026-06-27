package com.aleksa.jooqdemo.dto;

import java.math.BigDecimal;

public record HotelRevenueRankingDTO(
        Integer rank,
        String hotelName,
        BigDecimal revenue
) {
}
