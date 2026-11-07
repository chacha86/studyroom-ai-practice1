package com.studyroom.room;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class RoomQueryTest {

    @Autowired
    RoomQueryService roomQueryService;

    @Autowired
    StudyRoomRepository studyRoomRepository;

    @Test
    @DisplayName("[F02] 한 페이지에 20개씩 조회된다")
    void pageSize() {
        for (int i = 0; i < 25; i++) {
            studyRoomRepository.save(new StudyRoom("스터디룸 " + i, "서울", 4));
        }

        var page = roomQueryService.findRooms(null, 0);

        assertThat(page.getContent()).hasSize(20);
    }

    @Test
    @DisplayName("[F02] 지역으로 걸러 조회된다")
    void region() {
        for (int i = 0; i < 3; i++) {
            studyRoomRepository.save(new StudyRoom("부산룸 " + i, "부산-해운대", 6));
        }
        for (int i = 0; i < 2; i++) {
            studyRoomRepository.save(new StudyRoom("서울룸 " + i, "서울", 6));
        }

        var page = roomQueryService.findRooms("부산-해운대", 0);

        assertThat(page.getTotalElements()).isEqualTo(3);
    }
}
