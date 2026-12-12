package com.smu.league.controls.control.query.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

@Schema(name = "ControlAnalyseResponse")
public record ControlAnalyseResponse(
        @Schema(description = "KPIs globaux des contrôles") GlobalKpi globalKpi,
        @Schema(description = "Analyse par statut de contrôle") List<StatusStat> statusStats,
        @Schema(description = "Analyse par type de contrôle") List<TypeStat> typeStats,
        @Schema(description = "Top pharmacies par résultat net") List<PharmaStat> topPharmas,
        @Schema(description = "Évolution temporelle") List<TimelineStat> timelineStats,
        @Schema(description = "Records maximaux par granularité") MaxRecordsByGranularity maxRecords,
        @Schema(description = "Période analysée") Period period
) implements Serializable {

    public record GlobalKpi(
            @JsonProperty("totalControls") String totalcontrols,
            @JsonProperty("validatedControls") String validatedcontrols,
            @JsonProperty("totalPurchaseAmount") Double totalpurchaseamount,
            @JsonProperty("totalSaleAmount") Double totalsaleamount,
            @JsonProperty("totalGrossMargin") Double totalgrossmargin,
            @JsonProperty("totalNetResult") Double totalnetresult,
            @JsonProperty("totalLossAmount") Double totallossamount,
            @JsonProperty("totalIncidentCount") String totalincidentcount,
            @JsonProperty("totalCrashCount") String totalcrashcount,
            @JsonProperty("totalStockValue") Double totalstockvalue,
            @JsonProperty("avgCashBalance") Double avgcashbalance,
            @JsonProperty("avgBankBalance") Double avgbankbalance
    ) {}

    public record StatusStat(
            @JsonProperty("controlStatus") String controlstatus,
            @JsonProperty("count") String count,
            @JsonProperty("totalNetResult") Double totalnetresult,
            @JsonProperty("percentage") Double percentage
    ) {}

    public record TypeStat(
            @JsonProperty("controlType") String controltype,
            @JsonProperty("count") String count,
            @JsonProperty("totalNetResult") Double totalnetresult,
            @JsonProperty("avgGrossMargin") Double avggrossmargin,
            @JsonProperty("percentage") Double percentage
    ) {}

    public record PharmaStat(
            @JsonProperty("pharmacyCode") String pharmcode,
            @JsonProperty("pharmacyName") String pharmaname,
            @JsonProperty("controlCount") String controlcount,
            @JsonProperty("totalSaleAmount") Double totalsaleamount,
            @JsonProperty("totalNetResult") Double totalnetresult,
            @JsonProperty("totalLossAmount") Double totallossamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record TimelineStat(
            @JsonProperty("period") String period,
            @JsonProperty("controlCount") String controlcount,
            @JsonProperty("totalSaleAmount") Double totalsaleamount,
            @JsonProperty("totalNetResult") Double totalnetresult
    ) {}

    public record MaxRecordsByGranularity(
            @JsonProperty("day") GranularityStat day,
            @JsonProperty("week") GranularityStat week,
            @JsonProperty("month") GranularityStat month,
            @JsonProperty("year") GranularityStat year
    ) {}

    public record GranularityStat(
            @JsonProperty("period") String period,
            @JsonProperty("maxNetResult") Double maxnetresult,
            @JsonProperty("controlCount") String controlcount
    ) {}

    public record Period(
            @JsonProperty("dateDebut") String datedebut,
            @JsonProperty("dateFin") String datefin,
            @JsonProperty("daysCount") String dayscount
    ) {}
}