package com.studyroom.reservation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
            select count(r) > 0 from Reservation r
            where r.room.id = :roomId
              and r.status <> :canceled
              and r.startAt < :endAt
              and r.endAt > :startAt
            """)
    boolean existsOverlap(@Param("roomId") Long roomId,
                          @Param("startAt") LocalDateTime startAt,
                          @Param("endAt") LocalDateTime endAt,
                          @Param("canceled") ReservationStatus canceled);

    List<Reservation> findByMemberIdAndStartAtAfterOrderByStartAtAsc(Long memberId, LocalDateTime now);
}
