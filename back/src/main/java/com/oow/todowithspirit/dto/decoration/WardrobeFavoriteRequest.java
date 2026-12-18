package com.oow.todowithspirit.dto.decoration;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class WardrobeFavoriteRequest {

    @NotNull(message = "isFavorite is required")
    private Boolean isFavorite;
}
