package com.smu.league.expense.query.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

@Schema(name = "ExpenseAnalyseResponse")
public record ExpenseAnalyseResponse(
        @Schema(description = "KPIs globaux des dépenses") GlobalKpi globalKpi,
        @Schema(description = "Analyse par statut") List<StatusStat> statusStats,
        @Schema(description = "Top pharmacies par montant de dépenses") List<PharmaStat> topPharmas,
        @Schema(description = "Top types de dépenses") List<ExpenseTypeStat> topExpenseTypes,
        @Schema(description = "Top libellés de dépenses") List<ExpenseDetStat> topExpenseDets,
        @Schema(description = "Évolution temporelle") List<TimelineStat> timelineStats,
        @Schema(description = "Records maximaux par granularité") MaxRecordsByGranularity maxRecords,
        @Schema(description = "Période analysée") Period period
) implements Serializable {

    public record GlobalKpi(
            @JsonProperty("totalExpenses") String totalexpenses,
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
            @JsonProperty("pharmaCode") String pharmacode,
            @JsonProperty("pharmaName") String pharmaname,
            @JsonProperty("expenseCount") String expensecount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record ExpenseTypeStat(
            @JsonProperty("expenseTypeCode") String expensetypecode,
            @JsonProperty("expenseTypeName") String expensetypename,
            @JsonProperty("expenseCount") String expensecount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record ExpenseDetStat(
            @JsonProperty("expenseDetName") String expensedetname,
            @JsonProperty("expenseCount") String expensecount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record TimelineStat(
            @JsonProperty("period") String period,
            @JsonProperty("expenseCount") String expensecount,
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
            @JsonProperty("expenseCount") String expensecount
    ) {}

    public record Period(
            @JsonProperty("dateDebut") String datedebut,
            @JsonProperty("dateFin") String datefin,
            @JsonProperty("daysCount") String dayscount
    ) {}
}