package com.studyroom.room;

import com.studyroom.room.dto.RoomResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RoomQueryService {

    private static final int PAGE_SIZE = 20;

    private final StudyRoomRepository studyRoomRepository;

    public RoomQueryService(StudyRoomRepository studyRoomRepository) {
        this.studyRoomRepository = studyRoomRepository;
    }

    public Page<RoomResponse> findRooms(String region, int page) {
        PageRequest pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("id"));
        if (region == null || region.isBlank()) {
            return studyRoomRepository.findAll(pageable).map(RoomResponse::from);
        }
        return studyRoomRepository.findByRegion(region, pageable).map(RoomResponse::from);
    }
}
