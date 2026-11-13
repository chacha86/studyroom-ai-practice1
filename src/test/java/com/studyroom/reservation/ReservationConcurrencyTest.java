package com.studyroom.reservation;

import com.studyroom.member.MemberService;
import com.studyroom.room.StudyRoom;
import com.studyroom.room.StudyRoomRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ReservationConcurrencyTest {

    @Autowired
    ReservationService reservationService;

    @Autowired
    MemberService memberService;

    @Autowired
    StudyRoomRepository studyRoomRepository;

    @Test
    @DisplayName("[F03] 동시에 10명이 같은 시간대를 예약하면 1건만 성공한다")
    void concurrentReservation() throws Exception {
        Long roomId = studyRoomRepository.save(new StudyRoom("동시성룸", "동시성-테스트", 4)).getId();
        List<Long> memberIds = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            memberIds.add(memberService.signup("con-" + UUID.randomUUID() + "@example.com", "pw1234", "동시" + i));
        }
        LocalDateTime start = LocalDateTime.now().plusDays(2).withHour(14).withMinute(0).withSecond(0).withNano(0);

        ExecutorService pool = Executors.newFixedThreadPool(10);
        CountDownLatch ready = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();
        for (Long memberId : memberIds) {
            futures.add(pool.submit(() -> {
                ready.await();
                try {
                    reservationService.reserve(memberId, roomId, start, start.plusHours(2));
                    success.incrementAndGet();
                } catch (RuntimeException ignored) {
                }
                return null;
            }));
        }
        ready.countDown();
        for (Future<?> future : futures) {
            future.get(30, TimeUnit.SECONDS);
        }
        pool.shutdown();

        assertThat(success.get()).isEqualTo(1);
    }
}
