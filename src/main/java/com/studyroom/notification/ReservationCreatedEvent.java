package com.studyroom.notification;

import com.studyroom.reservation.ReservationStatus;

public record ReservationCreatedEvent(Long reservationId, String memberEmail, ReservationStatus status) {
}
