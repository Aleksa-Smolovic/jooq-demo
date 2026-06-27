package com.aleksa.jooqdemo.dto;

import java.math.BigDecimal;

public record RoomAvailabilityDTO(
        Long roomId,
        String hotelName,
        String roomNumber,
        String roomType,
        BigDecimal pricePerNight
) {}
