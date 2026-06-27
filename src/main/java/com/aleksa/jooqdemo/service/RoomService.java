package com.aleksa.jooqdemo.service;

import com.aleksa.jooqdemo.dto.CreateRoomDTO;
import com.aleksa.jooqdemo.dto.RoomDTO;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.aleksa.jooqdemo.jooq.Tables.ROOMS;

@Service
@Transactional
@RequiredArgsConstructor
public class RoomService {

    private final DSLContext dslContext;

    public void createRooms(List<CreateRoomDTO> rooms) {
        var records = rooms.stream()
                .map(room -> {
                    var record = dslContext.newRecord(ROOMS);
                    record.set(ROOMS.HOTEL_ID, room.hotelId());
                    record.set(ROOMS.ROOM_NUMBER, room.roomNumber());
                    record.set(ROOMS.ROOM_TYPE, room.roomType());
                    record.set(ROOMS.PRICE_PER_NIGHT, room.pricePerNight());
                    record.set(ROOMS.CAPACITY, room.capacity());
                    record.set(ROOMS.AVAILABLE, (byte) 1);
                    return record;
                })
                .toList();

        dslContext.batchInsert(records).execute();
    }

    public List<RoomDTO> getRoomsByHotelId(Long hotelId) {
        return dslContext
                .select()
                .from(ROOMS)
                .where(ROOMS.HOTEL_ID.eq(hotelId))
                .fetchInto(RoomDTO.class);
    }
}
