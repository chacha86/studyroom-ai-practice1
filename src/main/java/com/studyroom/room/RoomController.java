package com.studyroom.room;

import com.studyroom.room.dto.RoomResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomQueryService roomQueryService;

    public RoomController(RoomQueryService roomQueryService) {
        this.roomQueryService = roomQueryService;
    }

    @GetMapping
    public List<RoomResponse> rooms(@RequestParam(required = false) String region,
                                @RequestParam(defaultValue = "0") int page) {
        return roomQueryService.findRooms(region, page).getContent();
    }
}
