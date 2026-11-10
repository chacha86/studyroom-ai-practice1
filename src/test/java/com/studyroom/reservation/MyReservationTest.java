package com.studyroom.reservation;

import com.studyroom.member.MemberService;
import com.studyroom.reservation.dto.MyReservationResponse;
import com.studyroom.room.StudyRoom;
import com.studyroom.room.StudyRoomRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class MyReservationTest {

    @Autowired
    MyReservationService myReservationService;

    @Autowired
    ReservationService reservationService;

    @Autowired
    MemberService memberService;

    @Autowired
    StudyRoomRepository studyRoomRepository;

    private final LocalDateTime base = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);

    @Test
    @DisplayName("[F05] 본인 예약만 조회된다")
    void onlyMine() {
        Long me = memberService.signup("me@example.com", "pw1234", "나");
        Long other = memberService.signup("other@example.com", "pw1234", "남");
        Long roomId = studyRoomRepository.save(new StudyRoom("E룸", "서울", 4)).getId();
        reservationService.reserve(me, roomId, base, base.plusHours(1));
        reservationService.reserve(other, roomId, base.plusHours(2), base.plusHours(3));

        List<MyReservationResponse> mine = myReservationService.findMyReservations(me);

        assertThat(mine).hasSize(1);
    }

    @Test
    @DisplayName("다가오는 순으로 정렬된다")
    void sortedByStart() {
        Long me = memberService.signup("sort@example.com", "pw1234", "정렬");
        Long roomId = studyRoomRepository.save(new StudyRoom("F룸", "서울", 4)).getId();
        reservationService.reserve(me, roomId, base.plusDays(2), base.plusDays(2).plusHours(1));
        reservationService.reserve(me, roomId, base, base.plusHours(1));

        List<MyReservationResponse> mine = myReservationService.findMyReservations(me);

        assertThat(mine).extracting(MyReservationResponse::startAt).isSorted();
    }
}
