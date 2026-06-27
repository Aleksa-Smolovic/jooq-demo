package com.aleksa.jooqdemo.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record CreateHotelDTO(
        @NotBlank String name,
        @NotBlank String city,
        String address,
        BigDecimal rating
) {
}