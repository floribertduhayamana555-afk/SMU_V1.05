package com.smu.league.crash.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Crash response")
public record CrashResponse(
        String crashId,
        String crashCode,
        double amount,
        String username,
        String pharmacyCode,
        String pharmacyName,
        String motif,
        String status,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear
) implements Serializable {
}
