package com.smu.league.feign.query.query;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
@Schema(name = "Get By Purchase Analysis Query")
public record GetByPurchaseAnalysisQuery(
        @Schema(description = "Status", example = "", nullable = true) String status,
        @Schema(description = "Username", example = "", nullable = true) String username,
        @Schema(description = "Pharmacy code", example = "", nullable = true) String pharmacyCode,
        @NotNull(message = "This field must not be null") @Schema(description = "Start date", example = "2025-01-01") String start,
        @NotNull(message = "This field must not be null") @Schema(description = "End date", example = "2027-12-31") String end) implements Serializable {
}
