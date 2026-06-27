package com.aleksa.jooqdemo.service;

import com.aleksa.jooqdemo.dto.BookingDetailsDTO;
import com.aleksa.jooqdemo.dto.BookingSummaryDTO;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.aleksa.jooqdemo.jooq.Tables.*;
import static org.jooq.impl.DSL.field;

@Transactional
@RequiredArgsConstructor
@Service
public class BookingService {

    private final DSLContext dsl;

    public List<BookingSummaryDTO> getBookings() {
        return dsl.select(
                        BOOKINGS.ID,
                        CUSTOMERS.FIRST_NAME,
                        CUSTOMERS.LAST_NAME,
                        HOTELS.NAME,
                        ROOMS.ROOM_NUMBER,
                        BOOKINGS.CHECK_IN,
                        BOOKINGS.CHECK_OUT,
                        BOOKINGS.TOTAL_PRICE,
                        BOOKINGS.STATUS
                )
                .from(BOOKINGS)
                .join(CUSTOMERS)
                .on(BOOKINGS.CUSTOMER_ID.eq(CUSTOMERS.ID))
                .join(ROOMS)
                .on(BOOKINGS.ROOM_ID.eq(ROOMS.ID))
                .join(HOTELS)
                .on(ROOMS.HOTEL_ID.eq(HOTELS.ID))
                .fetch(record -> new BookingSummaryDTO(
                        record.get(BOOKINGS.ID),
                        record.get(CUSTOMERS.FIRST_NAME)
                                + " "
                                + record.get(CUSTOMERS.LAST_NAME),
                        record.get(HOTELS.NAME),
                        record.get(ROOMS.ROOM_NUMBER),
                        record.get(BOOKINGS.CHECK_IN),
                        record.get(BOOKINGS.CHECK_OUT),
                        record.get(BOOKINGS.TOTAL_PRICE),
                        record.get(BOOKINGS.STATUS)
                ));
    }

    public List<BookingDetailsDTO> getBookingDetails() {
        Field<Integer> nights = field("DATEDIFF({0}, {1})", Integer.class,
                BOOKINGS.CHECK_OUT, BOOKINGS.CHECK_IN);

        Field<String> checkInFormatted = field("DATE_FORMAT({0}, '%d %b %Y')", String.class,
                BOOKINGS.CHECK_IN);

        return dsl
                .select(
                        HOTELS.NAME,
                        ROOMS.ROOM_NUMBER,
                        checkInFormatted.as("check_in_formatted"),
                        nights.as("nights"),
                        BOOKINGS.TOTAL_PRICE
                )
                .from(BOOKINGS)
                .join(ROOMS).on(BOOKINGS.ROOM_ID.eq(ROOMS.ID))
                .join(HOTELS).on(ROOMS.HOTEL_ID.eq(HOTELS.ID))
                .orderBy(nights.desc())
                .fetch(record -> new BookingDetailsDTO(
                        record.get(HOTELS.NAME),
                        record.get("check_in_formatted", String.class),
                        record.get("nights", Integer.class),
                        record.get(BOOKINGS.TOTAL_PRICE)
                ));
    }

}
