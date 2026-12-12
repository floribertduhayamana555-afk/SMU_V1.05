package com.smu.league.user.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Logfailed Response")
public record LogfailedResponse(

        String logfailed,
        String logfailedCode,
        String username,
        String ipAddress,
        String userAgent,
        String deviceType,
        String operatingSystem,
        String browser,
        String country,
        String city,
        String failureReason,
        String logCreatedDate,
        String logCreatedAt,
        String logCreatedMonth,
        String logCreatedYear,
        String logUpdatedDate
) implements Serializable {
}