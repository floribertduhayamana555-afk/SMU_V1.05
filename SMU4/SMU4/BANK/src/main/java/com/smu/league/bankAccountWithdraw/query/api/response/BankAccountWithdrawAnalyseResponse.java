package com.smu.league.bankAccountWithdraw.query.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

@Schema(name = "BankAccountWithdrawAnalyseResponse")
public record BankAccountWithdrawAnalyseResponse(
        @Schema(description = "KPIs globaux des retraits") GlobalKpi globalKpi,
        @Schema(description = "Analyse par statut") List<StatusStat> statusStats,
        @Schema(description = "Top pharmacies par montant de retraits") List<PharmaStat> topPharmas,
        @Schema(description = "Top propriétaires de comptes") List<OwnerStat> topOwners,
        @Schema(description = "Top motifs de retrait") List<MotifStat> topMotifs,
        @Schema(description = "Évolution temporelle") List<TimelineStat> timelineStats,
        @Schema(description = "Records maximaux par granularité") MaxRecordsByGranularity maxRecords,
        @Schema(description = "Période analysée") Period period
) implements Serializable {

    public record GlobalKpi(
            @JsonProperty("totalWithdraws") String totalwithdraws,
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
            @JsonProperty("withdrawCount") String withdrawcount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record OwnerStat(
            @JsonProperty("accountNo") String accountno,
            @JsonProperty("ownerFullname") String ownerfullname,
            @JsonProperty("withdrawCount") String withdrawcount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record MotifStat(
            @JsonProperty("motif") String motif,
            @JsonProperty("withdrawCount") String withdrawcount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record TimelineStat(
            @JsonProperty("period") String period,
            @JsonProperty("withdrawCount") String withdrawcount,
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
            @JsonProperty("withdrawCount") String withdrawcount
    ) {}

    public record Period(
            @JsonProperty("dateDebut") String datedebut,
            @JsonProperty("dateFin") String datefin,
            @JsonProperty("daysCount") String dayscount
    ) {}
}