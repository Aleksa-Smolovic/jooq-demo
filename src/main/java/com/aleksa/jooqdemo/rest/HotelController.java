package com.aleksa.jooqdemo.rest;

import com.aleksa.jooqdemo.domain.Hotel;
import com.aleksa.jooqdemo.dto.*;
import com.aleksa.jooqdemo.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    @GetMapping
    public List<HotelDTO> getAll() {
        return hotelService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<HotelDTO> getById(@PathVariable Long id) {
        return hotelService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<HotelDTO> create(@Valid @RequestBody CreateHotelDTO request) {
        HotelDTO created = hotelService.create(request);
        return ResponseEntity.created(
                        URI.create("/api/hotels/" + created.id()))
                .body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean deleted = hotelService.delete(id);
        return deleted
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/stats")
    public List<HotelStatsDTO> stats() {
        return hotelService.getHotelStats();
    }

    @GetMapping("/available")
    public List<RoomAvailabilityDTO> available(
            @RequestParam LocalDate checkIn,
            @RequestParam LocalDate checkOut
    ) {
        return hotelService.findAvailableRooms(checkIn, checkOut);
    }

    @GetMapping("/ranking")
    public List<HotelRevenueRankingDTO> ranking() {
        return hotelService.getHotelRanking();
    }

    @GetMapping("/search")
    public List<HotelDTO> searchHotels(@RequestParam(required = false) String city,
                                       @RequestParam(required = false) BigDecimal minRating,
                                       @RequestParam(required = false) String roomType) {
        return hotelService.searchHotels(city, minRating, roomType);
    }
}