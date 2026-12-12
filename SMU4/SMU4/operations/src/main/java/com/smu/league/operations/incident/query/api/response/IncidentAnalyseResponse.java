package com.smu.league.operations.query.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

@Schema(name = "IncidentAnalyseResponse")
public record IncidentAnalyseResponse(
        @Schema(description = "KPIs globaux des incidents") GlobalKpi globalKpi,
        @Schema(description = "Analyse par statut") List<StatusStat> statusStats,
        @Schema(description = "Top pharmacies par montant d'incident") List<PharmaStat> topPharmas,
        @Schema(description = "Top utilisateurs déclarants") List<UserStat> topUsers,
        @Schema(description = "Top produits impactés") List<ProductStat> topProducts,
        @Schema(description = "Évolution temporelle") List<TimelineStat> timelineStats,
        @Schema(description = "Records maximaux par granularité") MaxRecordsByGranularity maxRecords,
        @Schema(description = "Période analysée") Period period
) implements Serializable {

    public record GlobalKpi(
            @JsonProperty("totalIncidents") String totalincidents,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("averageAmount") Double averageamount,
            @JsonProperty("maxAmount") Double maxamount,
            @JsonProperty("minAmount") Double minamount,
            @JsonProperty("totalQuantity") Double totalquantity
    ) {}

    public record StatusStat(
            @JsonProperty("status") String status,
            @JsonProperty("count") String count,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentage") Double percentage
    ) {}

    public record PharmaStat(
            @JsonProperty("pharmacyCode") String pharmcode,
            @JsonProperty("pharmacyName") String pharmaname,
            @JsonProperty("incidentCount") String incidentcount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record UserStat(
            @JsonProperty("username") String username,
            @JsonProperty("incidentCount") String incidentcount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record ProductStat(
            @JsonProperty("productCode") String productcode,
            @JsonProperty("productName") String productname,
            @JsonProperty("incidentCount") String incidentcount,
            @JsonProperty("totalQuantity") Double totalquantity,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record TimelineStat(
            @JsonProperty("period") String period,
            @JsonProperty("incidentCount") String incidentcount,
            @JsonProperty("totalAmount") Double totalamount
    ) {}

    public record MaxRecordsByGranularity(
            @JsonProperty("day") GranularityStat day,
            @JsonProperty("week") GranularityStat week,
            @JsonProperty("month") GranularityStat month,
            @JsonProperty("year") GranularityStat year
    ) {}

    public record GranularityStat(
            @JsonProperty("period") String period,
            @JsonProperty("maxAmount") Double maxamount,
            @JsonProperty("incidentCount") String incidentcount
    ) {}

    public record Period(
            @JsonProperty("dateDebut") String datedebut,
            @JsonProperty("dateFin") String datefin,
            @JsonProperty("daysCount") String dayscount
    ) {}
}