package com.oow.todowithspirit.dto.spirit;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class SpiritMeetSelectRequest {

    // 고른 후보 위치 (후보 응답의 candidates[].slot)
    @NotNull(message = "slot is required")
    private Integer slot;
}
