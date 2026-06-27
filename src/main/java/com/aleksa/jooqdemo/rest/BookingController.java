package com.aleksa.jooqdemo.rest;

import com.aleksa.jooqdemo.dto.BookingDetailsDTO;
import com.aleksa.jooqdemo.dto.BookingSummaryDTO;
import com.aleksa.jooqdemo.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping
    public List<BookingSummaryDTO> bookings() {
        return bookingService.getBookings();
    }

    @GetMapping("/details")
    public List<BookingDetailsDTO> getBookingDetails() {
        return bookingService.getBookingDetails();
    }

}
