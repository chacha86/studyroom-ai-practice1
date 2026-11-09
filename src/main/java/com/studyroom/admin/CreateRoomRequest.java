package com.studyroom.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateRoomRequest(
        @NotBlank String name,
        @NotBlank String region,
        @Positive int capacity
) {
}
