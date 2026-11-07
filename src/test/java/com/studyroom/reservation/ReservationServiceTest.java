package com.studyroom.reservation;

import com.studyroom.member.MemberService;
import com.studyroom.room.StudyRoom;
import com.studyroom.room.StudyRoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class ReservationServiceTest {

    @Autowired
    ReservationService reservationService;

    @Autowired
    MemberService memberService;

    @Autowired
    StudyRoomRepository studyRoomRepository;

    private Long memberId;
    private Long roomId;
    private final LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);

    @BeforeEach
    void setUp() {
        memberId = memberService.signup("rsv@example.com", "pw1234", "예약자");
        roomId = studyRoomRepository.save(new StudyRoom("A룸", "서울", 4)).getId();
    }

    @Test
    @DisplayName("[F03] 예약이 생성된다")
    void reserve() {
        assertThat(reservationService.reserve(memberId, roomId, start, start.plusHours(2))).isNotNull();
    }

    @Test
    @DisplayName("[F03] 겹치는 시간대 예약은 거절된다")
    void overlap() {
        reservationService.reserve(memberId, roomId, start, start.plusHours(2));

        assertThatThrownBy(() -> reservationService.reserve(memberId, roomId, start.plusHours(1), start.plusHours(3)))
                .isInstanceOf(IllegalStateException.class);
    }
}
