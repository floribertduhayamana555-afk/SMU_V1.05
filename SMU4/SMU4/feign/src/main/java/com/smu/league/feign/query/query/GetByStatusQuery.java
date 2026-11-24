package com.smu.league.feign.query.query;

import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;

public record GetByStatusQuery(
        @NotBlank(message = "This field is required")
        String status
) implements Serializable {
}
