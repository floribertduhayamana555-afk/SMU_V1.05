package com.smu.league.closure.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Closure response")
public record ClosureResponse(
        String closureId,
        String closureCode,
        String username,
        double amount,
        double physicalAmount,
        double perte,
        double excess,
        String iissuedAt,
        String pharmacyCode,
        String pharmacyName,
        String status,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear
) implements Serializable {}
