package com.aleksa.jooqdemo.dto;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record HotelDTO(
        Long id,
        String name,
        String city,
        String address,
        BigDecimal rating
) {
}
