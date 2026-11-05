package com.studyroom.reservation;

import com.studyroom.member.Member;
import com.studyroom.member.MemberRepository;
import com.studyroom.room.StudyRoom;
import com.studyroom.room.StudyRoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final StudyRoomRepository studyRoomRepository;
    private final MemberRepository memberRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              StudyRoomRepository studyRoomRepository,
                              MemberRepository memberRepository) {
        this.reservationRepository = reservationRepository;
        this.studyRoomRepository = studyRoomRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public Long reserve(Long memberId, Long roomId, LocalDateTime startAt, LocalDateTime endAt) {
        StudyRoom room = studyRoomRepository.findByIdForUpdate(roomId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 스터디룸입니다."));
        if (!startAt.isBefore(endAt)) {
            throw new IllegalArgumentException("종료 시각은 시작 시각보다 늦어야 합니다.");
        }
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));
        Reservation reservation = reservationRepository.save(new Reservation(room, member, startAt, endAt));
        return reservation.getId();
    }
}
