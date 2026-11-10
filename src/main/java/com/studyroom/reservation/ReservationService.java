package com.studyroom.reservation;

import com.studyroom.member.Member;
import com.studyroom.member.MemberRepository;
import com.studyroom.notification.ReservationCreatedEvent;
import com.studyroom.room.StudyRoom;
import com.studyroom.room.StudyRoomRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final StudyRoomRepository studyRoomRepository;
    private final MemberRepository memberRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ReservationService(ReservationRepository reservationRepository,
                              StudyRoomRepository studyRoomRepository,
                              MemberRepository memberRepository,
                              ApplicationEventPublisher eventPublisher) {
        this.reservationRepository = reservationRepository;
        this.studyRoomRepository = studyRoomRepository;
        this.memberRepository = memberRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Long reserve(Long memberId, Long roomId, LocalDateTime startAt, LocalDateTime endAt) {
        StudyRoom room = studyRoomRepository.findByIdForUpdate(roomId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 스터디룸입니다."));
        if (!startAt.isBefore(endAt)) {
            throw new IllegalArgumentException("종료 시각은 시작 시각보다 늦어야 합니다.");
        }
        if (reservationRepository.existsOverlap(roomId, startAt, endAt, ReservationStatus.CANCELED)) {
            throw new IllegalStateException("이미 예약된 시간대입니다.");
        }
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));
        Reservation reservation = reservationRepository.save(new Reservation(room, member, startAt, endAt));
        eventPublisher.publishEvent(
                new ReservationCreatedEvent(reservation.getId(), member.getEmail(), reservation.getStatus()));
        return reservation.getId();
    }

    @Transactional
    public void cancel(Long memberId, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 예약입니다."));
        if (!reservation.getMember().getId().equals(memberId)) {
            throw new IllegalArgumentException("본인 예약만 취소할 수 있습니다.");
        }
        if (!LocalDateTime.now().isBefore(reservation.getStartAt().minusHours(1))) {
            throw new IllegalStateException("시작 1시간 전까지만 취소할 수 있습니디.");
        }
        reservation.cancel();
    }
}
