package com.studyroom.reservation.dto;

import com.studyroom.reservation.Reservation;
import com.studyroom.reservation.ReservationStatus;

import java.time.LocalDateTime;

public record MyReservationResponse(Long id, String roomName, LocalDateTime startAt, LocalDateTime endAt,
                                    ReservationStatus status) {

    public static MyReservationResponse from(Reservation reservation) {
        return new MyReservationResponse(reservation.getId(), reservation.getRoom().getName(),
                reservation.getStartAt(), reservation.getEndAt(), reservation.getStatus());
    }
}
