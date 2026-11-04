package com.studyroom.reservation.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateReservationRequest(
        @NotNull Long roomId,
        @NotNull LocalDateTime startAt,
        @NotNull LocalDateTime endAt
) {
}
