package com.smu.league.crash.query.api.response;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
@Schema(name = "CrashSumByStatusResponse")
public record CrashSumByStatusResponse(
        double amount,
        String pharmacyCode,
        String pharmacyName,
        String status
)implements Serializable{ }
