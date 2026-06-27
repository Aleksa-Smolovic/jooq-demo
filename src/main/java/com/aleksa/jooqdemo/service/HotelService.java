package com.aleksa.jooqdemo.service;

import com.aleksa.jooqdemo.dto.*;
import lombok.RequiredArgsConstructor;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.aleksa.jooqdemo.jooq.Tables.BOOKINGS;
import static com.aleksa.jooqdemo.jooq.Tables.ROOMS;
import static com.aleksa.jooqdemo.jooq.tables.Hotels.HOTELS;
import static org.jooq.impl.DSL.*;

@Service
@RequiredArgsConstructor
@Transactional
public class HotelService {

    private final DSLContext dslContext;

    public List<HotelDTO> getAll() {
        return dslContext
                .select(
                        HOTELS.ID,
                        HOTELS.NAME,
                        HOTELS.CITY,
                        HOTELS.ADDRESS,
                        HOTELS.RATING
                )
                .from(HOTELS)
                .fetch(record -> HotelDTO.builder()
                        .id(record.get(HOTELS.ID))
                        .name(record.get(HOTELS.NAME))
                        .city(record.get(HOTELS.CITY))
                        .address(record.get(HOTELS.ADDRESS))
                        .rating(record.get(HOTELS.RATING))
                        .build());
    }

    public Optional<HotelDTO> findById(Long id) {
        return dslContext
                .select(
                        HOTELS.ID,
                        HOTELS.NAME,
                        HOTELS.CITY,
                        HOTELS.ADDRESS,
                        HOTELS.RATING
                )
                .from(HOTELS)
                .where(HOTELS.ID.eq(id))
                .fetchOptional(record -> HotelDTO.builder()
                        .id(record.get(HOTELS.ID))
                        .name(record.get(HOTELS.NAME))
                        .city(record.get(HOTELS.CITY))
                        .address(record.get(HOTELS.ADDRESS))
                        .rating(record.get(HOTELS.RATING))
                        .build());
    }

    public HotelDTO create(CreateHotelDTO request) {
        return dslContext
                .insertInto(HOTELS)
                .set(HOTELS.NAME, request.name())
                .set(HOTELS.CITY, request.city())
                .set(HOTELS.ADDRESS, request.address())
                .set(HOTELS.RATING, request.rating())
                .returning()
                .fetchOne(record -> HotelDTO.builder()
                        .id(record.get(HOTELS.ID))
                        .name(record.get(HOTELS.NAME))
                        .city(record.get(HOTELS.CITY))
                        .address(record.get(HOTELS.ADDRESS))
                        .rating(record.get(HOTELS.RATING))
                        .build());
    }

    public boolean delete(Long id) {
        return dslContext
                .deleteFrom(HOTELS)
                .where(HOTELS.ID.eq(id))
                .execute() > 0;
    }

    public List<HotelStatsDTO> getHotelStats() {
        Field<Integer> roomCount = countDistinct(ROOMS.ID).as("room_count");
        Field<Integer> bookingCount = countDistinct(BOOKINGS.ID).as("booking_count");
        Field<BigDecimal> revenue = sum(BOOKINGS.TOTAL_PRICE).as("revenue");


        return dslContext.select(
                        HOTELS.ID,
                        HOTELS.NAME,
                        roomCount,
                        bookingCount,
                        revenue
                )
                .from(HOTELS)
                .leftJoin(ROOMS)
                .on(HOTELS.ID.eq(ROOMS.HOTEL_ID))
                .leftJoin(BOOKINGS)
                .on(ROOMS.ID.eq(BOOKINGS.ROOM_ID))
                .groupBy(HOTELS.ID, HOTELS.NAME)
                .fetch(record -> new HotelStatsDTO(
                        record.get(HOTELS.ID),
                        record.get(HOTELS.NAME),
                        record.get(roomCount),
                        record.get(bookingCount),
                        record.get(revenue)
                ));
    }

    public List<RoomAvailabilityDTO> findAvailableRooms(
            LocalDate checkIn,
            LocalDate checkOut
    ) {

        return dslContext.select(
                        ROOMS.ID,
                        HOTELS.NAME,
                        ROOMS.ROOM_NUMBER,
                        ROOMS.ROOM_TYPE,
                        ROOMS.PRICE_PER_NIGHT)
                .from(ROOMS)
                .join(HOTELS)
                .on(ROOMS.HOTEL_ID.eq(HOTELS.ID))
                .whereNotExists(
                        dslContext.selectOne()
                                .from(BOOKINGS)
                                .where(BOOKINGS.ROOM_ID.eq(ROOMS.ID)
                                        .and(BOOKINGS.CHECK_IN.lt(checkOut))
                                        .and(BOOKINGS.CHECK_OUT.gt(checkIn)))
                )
                .fetch(record -> new RoomAvailabilityDTO(
                        record.get(ROOMS.ID),
                        record.get(HOTELS.NAME),
                        record.get(ROOMS.ROOM_NUMBER),
                        record.get(ROOMS.ROOM_TYPE),
                        record.get(ROOMS.PRICE_PER_NIGHT)
                ));
    }

    public List<HotelRevenueRankingDTO> getHotelRanking() {
        Field<Integer> ranking = rank().over(orderBy(sum(BOOKINGS.TOTAL_PRICE).desc())).as("ranking");
        Field<BigDecimal> revenue = sum(BOOKINGS.TOTAL_PRICE).as("revenue");

        return dslContext.select(
                        ranking,
                        HOTELS.NAME,
                        revenue
                )
                .from(HOTELS)
                .join(ROOMS)
                .on(HOTELS.ID.eq(ROOMS.HOTEL_ID))
                .leftJoin(BOOKINGS)
                .on(ROOMS.ID.eq(BOOKINGS.ROOM_ID))
                .groupBy(
                        HOTELS.ID,
                        HOTELS.NAME
                )
                .orderBy(revenue.desc())
                .fetch()
                .map(record -> new HotelRevenueRankingDTO(
                        record.value1(),
                        record.value2(),
                        record.value3()
                ));
    }

    public List<HotelDTO> searchHotels(String city, BigDecimal minRating, String roomType) {
        var conditions = new ArrayList<Condition>();

        if (city != null && !city.isBlank())
            conditions.add(HOTELS.CITY.eq(city));

        if (minRating != null)
            conditions.add(HOTELS.RATING.ge(minRating));

        if (roomType != null && !roomType.isBlank())
            conditions.add(
                    exists(
                            selectOne().from(ROOMS)
                                    .where(ROOMS.HOTEL_ID.eq(HOTELS.ID))
                                    .and(ROOMS.ROOM_TYPE.eq(roomType))
                    )
            );

        return dslContext
                .select(HOTELS.ID, HOTELS.NAME, HOTELS.CITY, HOTELS.ADDRESS, HOTELS.RATING)
                .from(HOTELS)
                .where(conditions)
                .fetch(record -> HotelDTO.builder()
                        .id(record.get(HOTELS.ID))
                        .name(record.get(HOTELS.NAME))
                        .city(record.get(HOTELS.CITY))
                        .address(record.get(HOTELS.ADDRESS))
                        .rating(record.get(HOTELS.RATING))
                        .build());
    }
}