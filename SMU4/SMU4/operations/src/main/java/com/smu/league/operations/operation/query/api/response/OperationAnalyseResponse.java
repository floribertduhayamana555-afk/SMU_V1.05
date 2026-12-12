package com.smu.league.operations.query.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

@Schema(name = "OperationAnalyseResponse")
public record OperationAnalyseResponse(
        @Schema(description = "KPIs globaux du journal d'audit") GlobalKpi globalKpi,
        @Schema(description = "Analyse par statut") List<StatusStat> statusStats,
        @Schema(description = "Analyse par type d'opération") List<TypeStat> typeStats,
        @Schema(description = "Top pharmacies les plus modifiées") List<PharmaStat> topPharmas,
        @Schema(description = "Top utilisateurs les plus actifs") List<UserStat> topUsers,
        @Schema(description = "Évolution temporelle") List<TimelineStat> timelineStats,
        @Schema(description = "Records maximaux par granularité") MaxRecordsByGranularity maxRecords,
        @Schema(description = "Période analysée") Period period
) implements Serializable {

    // DTO interne pour le mapping SQL (3 champs)
    public record GlobalKpiSql(
            @JsonProperty("totaloperations") String totaloperations,
            @JsonProperty("uniqueusers") String uniqueusers,
            @JsonProperty("uniquepharmas") String uniquepharmas
    ) {}

    // DTO final exposé dans la réponse (4 champs)
    public record GlobalKpi(
            @JsonProperty("totalOperations") String totaloperations,
            @JsonProperty("uniqueUsers") String uniqueusers,
            @JsonProperty("uniquePharmas") String uniquepharmas,
            @JsonProperty("operationsPerDay") Double operationsperday
    ) {}

    public record StatusStat(
            @JsonProperty("status") String status,
            @JsonProperty("count") String count,
            @JsonProperty("percentage") Double percentage
    ) {}

    public record TypeStat(
            @JsonProperty("operationName") String operationname,
            @JsonProperty("count") String count,
            @JsonProperty("percentage") Double percentage
    ) {}

    public record PharmaStat(
            @JsonProperty("pharmacyCode") String pharmcode,
            @JsonProperty("pharmacyName") String pharmaname,
            @JsonProperty("operationCount") String operationcount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record UserStat(
            @JsonProperty("username") String username,
            @JsonProperty("operationCount") String operationcount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record TimelineStat(
            @JsonProperty("period") String period,
            @JsonProperty("operationCount") String operationcount
    ) {}

    public record MaxRecordsByGranularity(
            @JsonProperty("day") GranularityStat day,
            @JsonProperty("week") GranularityStat week,
            @JsonProperty("month") GranularityStat month,
            @JsonProperty("year") GranularityStat year
    ) {}

    public record GranularityStat(
            @JsonProperty("period") String period,
            @JsonProperty("operationCount") String operationcount
    ) {}

    public record Period(
            @JsonProperty("dateDebut") String datedebut,
            @JsonProperty("dateFin") String datefin,
            @JsonProperty("daysCount") String dayscount
    ) {}
}