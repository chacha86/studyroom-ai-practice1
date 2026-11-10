package com.studyroom.notification;

import com.studyroom.member.MemberService;
import com.studyroom.reservation.ReservationService;
import com.studyroom.room.StudyRoom;
import com.studyroom.room.StudyRoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class NotificationTest {

    @TestConfiguration
    static class FakeMailConfig {

        @Bean
        @Primary
        FakeMailSender fakeMailSender() {
            return new FakeMailSender();
        }
    }

    static class FakeMailSender implements MailSender {

        final AtomicInteger attempts = new AtomicInteger();
        final AtomicInteger sent = new AtomicInteger();
        volatile boolean failFirst;

        @Override
        public void send(String to, String subject, String body) {
            int attempt = attempts.incrementAndGet();
            if (failFirst && attempt == 1) {
                throw new IllegalStateException("메일 서버 일시 오류");
            }
            sent.incrementAndGet();
        }
    }

    @Autowired
    FakeMailSender fakeMailSender;

    @Autowired
    ReservationService reservationService;

    @Autowired
    MemberService memberService;

    @Autowired
    StudyRoomRepository studyRoomRepository;

    @BeforeEach
    void reset() {
        fakeMailSender.attempts.set(0);
        fakeMailSender.sent.set(0);
        fakeMailSender.failFirst = false;
    }

    @Test
    @DisplayName("[F07] 예약 확정 시 메일이 발송된다")
    void sendMailOnConfirm() throws Exception {
        reserveOnce();

        waitUntil(() -> fakeMailSender.sent.get() >= 1);

        assertThat(fakeMailSender.sent.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("[F07] 메일 발송 실패 시 재시도한다")
    void retryOnFailure() throws Exception {
        fakeMailSender.failFirst = true;

        reserveOnce();

        waitUntil(() -> fakeMailSender.attempts.get() >= 2);
        assertThat(fakeMailSender.attempts.get()).isEqualTo(2);
    }

    private void reserveOnce() {
        Long memberId = memberService.signup("mail-" + UUID.randomUUID() + "@example.com", "pw1234", "알림");
        Long roomId = studyRoomRepository.save(new StudyRoom("알림룸", "알림-테스트", 4)).getId();
        LocalDateTime start = LocalDateTime.now().plusDays(3).withHour(10).withMinute(0).withSecond(0).withNano(0);
        reservationService.reserve(memberId, roomId, start, start.plusHours(1));
    }

    private void waitUntil(BooleanSupplier condition) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 2000;
        while (!condition.getAsBoolean() && System.currentTimeMillis() < deadline) {
            Thread.sleep(50);
        }
    }
}
