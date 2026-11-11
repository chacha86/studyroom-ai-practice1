package com.studyroom.admin;

import com.studyroom.global.auth.AdminOnly;
import com.studyroom.room.StudyRoom;
import com.studyroom.room.StudyRoomRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/rooms")
public class AdminRoomController {

    private final StudyRoomRepository studyRoomRepository;

    public AdminRoomController(StudyRoomRepository studyRoomRepository) {
        this.studyRoomRepository = studyRoomRepository;
    }

    @AdminOnly
    @PostMapping
    public ResponseEntity<Long> create(@RequestBody @Valid CreateRoomRequest request) {
        StudyRoom room = studyRoomRepository.save(new StudyRoom(request.name(), request.region(), request.capacity()));
        return ResponseEntity.ok(room.getId());
    }
}
