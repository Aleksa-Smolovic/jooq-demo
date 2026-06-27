package com.aleksa.jooqdemo.dto;

import java.math.BigDecimal;

public record CreateRoomDTO(
        Long hotelId,
        String roomNumber,
        String roomType,
        BigDecimal pricePerNight,
        Integer capacity
) {}