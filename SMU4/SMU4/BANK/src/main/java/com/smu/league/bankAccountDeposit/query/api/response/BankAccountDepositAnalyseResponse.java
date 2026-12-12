package com.smu.league.bankAccountDeposit.query.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

@Schema(name = "BankAccountDepositAnalyseResponse")
public record BankAccountDepositAnalyseResponse(
        @Schema(description = "KPIs globaux des dépôts") GlobalKpi globalKpi,
        @Schema(description = "Analyse par statut") List<StatusStat> statusStats,
        @Schema(description = "Top pharmacies par montant de dépôts") List<PharmaStat> topPharmas,
        @Schema(description = "Top propriétaires de comptes") List<OwnerStat> topOwners,
        @Schema(description = "Top motifs de dépôt") List<MotifStat> topMotifs,
        @Schema(description = "Évolution temporelle") List<TimelineStat> timelineStats,
        @Schema(description = "Records maximaux par granularité") MaxRecordsByGranularity maxRecords,
        @Schema(description = "Période analysée") Period period
) implements Serializable {

    public record GlobalKpi(
            @JsonProperty("totalDeposits") String totaldeposits,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("averageAmount") Double averageamount,
            @JsonProperty("maxAmount") Double maxamount,
            @JsonProperty("minAmount") Double minamount
    ) {}

    public record StatusStat(
            @JsonProperty("status") String status,
            @JsonProperty("count") String count,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentage") Double percentage
    ) {}

    public record PharmaStat(
            @JsonProperty("pharmacyCode") String pharmacycode,
            @JsonProperty("pharmacyName") String pharmacyname,
            @JsonProperty("depositCount") String depositcount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record OwnerStat(
            @JsonProperty("accountNo") String accountno,
            @JsonProperty("ownerFullname") String ownerfullname,
            @JsonProperty("depositCount") String depositcount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record MotifStat(
            @JsonProperty("motif") String motif,
            @JsonProperty("depositCount") String depositcount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record TimelineStat(
            @JsonProperty("period") String period,
            @JsonProperty("depositCount") String depositcount,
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
            @JsonProperty("depositCount") String depositcount
    ) {}

    public record Period(
            @JsonProperty("dateDebut") String datedebut,
            @JsonProperty("dateFin") String datefin,
            @JsonProperty("daysCount") String dayscount
    ) {}
}