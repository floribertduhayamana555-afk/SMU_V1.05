package com.smu.league.settings.stockchechedbook.query.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "StockAnalyseResponse")
public record StockAnalyseResponse(
        @Schema(description = "KPIs globaux du stock") GlobalKpi globalKpi,
        @Schema(description = "Analyse par statut") List<StatusStat> statusStats,
        @Schema(description = "Top pharmacies par valeur de stock") List<PharmaStat> topPharmas,
        @Schema(description = "Top produits par quantité") List<ProductStat> topProducts,
        @Schema(description = "Évolution temporelle") List<TimelineStat> timelineStats,
        @Schema(description = "Records maximaux par granularité") MaxRecordsByGranularity maxRecords,
        @Schema(description = "Période analysée") Period period
) implements Serializable {

    public record GlobalKpi(
            @JsonProperty("totalStockItems") String totalstockitems,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("totalQuantity") Double totalquantity,
            @JsonProperty("averageAmount") Double averageamount,
            @JsonProperty("maxAmount") Double maxamount,
            @JsonProperty("minAmount") Double minamount
    ) {}

    public record StatusStat(
            @JsonProperty("status") String status,
            @JsonProperty("count") String count,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("totalQuantity") Double totalquantity,
            @JsonProperty("percentage") Double percentage
    ) {}

    public record PharmaStat(
            @JsonProperty("pharmaCode") String pharmacode,
            @JsonProperty("pharmaName") String pharmaname,
            @JsonProperty("stockCount") String stockcount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("totalQuantity") Double totalquantity,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record ProductStat(
            @JsonProperty("productCode") String productcode,
            @JsonProperty("productName") String productname,
            @JsonProperty("totalQuantity") Double totalquantity,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("stockCount") String stockcount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record TimelineStat(
            @JsonProperty("period") String period,
            @JsonProperty("stockCount") String stockcount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("totalQuantity") Double totalquantity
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
            @JsonProperty("stockCount") String stockcount
    ) {}

    public record Period(
            @JsonProperty("dateDebut") String datedebut,
            @JsonProperty("dateFin") String datefin,
            @JsonProperty("daysCount") String dayscount
    ) {}
}