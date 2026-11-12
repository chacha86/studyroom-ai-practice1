package com.studyroom.room.dto;

import com.studyroom.room.StudyRoom;

public record RoomResponse(Long id, String name, String region, int capacity) {

    public static RoomResponse from(StudyRoom room) {
        return new RoomResponse(room.getId(), room.getName(), room.getRegion(), room.getCapacity());
    }
}
