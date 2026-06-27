package com.aleksa.jooqdemo.rest;

import com.aleksa.jooqdemo.dto.CreateRoomDTO;
import com.aleksa.jooqdemo.dto.RoomDTO;
import com.aleksa.jooqdemo.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    public void batchInsertRooms(@RequestBody List<CreateRoomDTO> createRoomDTO) {
        roomService.createRooms(createRoomDTO);
    }

    @GetMapping("/{hotelId}")
    public List<RoomDTO> getRoomsByHotel(@PathVariable Long hotelId) {
        return roomService.getRoomsByHotelId(hotelId);
    }

}
