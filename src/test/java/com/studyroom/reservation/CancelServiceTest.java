package com.studyroom.reservation;

import com.studyroom.member.MemberService;
import com.studyroom.room.StudyRoom;
import com.studyroom.room.StudyRoomRepository;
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
class CancelServiceTest {

    @Autowired
    ReservationService reservationService;

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    MemberService memberService;

    @Autowired
    StudyRoomRepository studyRoomRepository;

    @Test
    @DisplayName("[F04] 시작 2시간 전에는 취소된다")
    void cancelTwoHoursBefore() {
        Long memberId = memberService.signup("cancel1@example.com", "pw1234", "취소1");
        Long roomId = studyRoomRepository.save(new StudyRoom("C룸", "서울", 4)).getId();
        LocalDateTime start = LocalDateTime.now().plusHours(2);
        Long id = reservationService.reserve(memberId, roomId, start, start.plusHours(1));

        reservationService.cancel(memberId, id);

        assertThat(reservationRepository.findById(id).orElseThrow().getStatus()).isEqualTo(ReservationStatus.CANCELED);
    }

    @Test
    @DisplayName("[F04] 시작 30분 전에는 취소가 거절된다")
    void cancelThirtyMinutesBefore() {
        Long memberId = memberService.signup("cancel2@example.com", "pw1234", "취소2");
        Long roomId = studyRoomRepository.save(new StudyRoom("D룸", "서울", 4)).getId();
        LocalDateTime start = LocalDateTime.now().plusMinutes(30);
        Long id = reservationService.reserve(memberId, roomId, start, start.plusHours(1));

        assertThatThrownBy(() -> reservationService.cancel(memberId, id))
                .isInstanceOf(IllegalStateException.class);
    }
}
