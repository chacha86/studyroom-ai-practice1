package com.studyroom.notification;

import com.studyroom.reservation.ReservationStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ReservationMailListener {

    private final MailSender mailSender;

    public ReservationMailListener(MailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onReservationCreated(ReservationCreatedEvent event) {
        if (event.status() != ReservationStatus.CONFIRMED) {
            return;
        }
        mailSender.send(event.memberEmail(), "[스터디룸] 예약이 확정되었습니다",
                "예약 번호 " + event.reservationId() + " 예약이 확정되었습니다.");
    }
}
