package com.smu.league.settings.stock.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

@Schema(name = "StockAnalyseResponse")
public record StockAnalyseResponse(

    @Schema(description = "KPIs globaux de la période")
    GlobalKpi globalKpi,

    @Schema(description = "Analyse par statut")
    List<StatusStat> statusStats,

    @Schema(description = "Top pharmacies par valeur de stock")
    List<PharmaStat> topPharmas,

    @Schema(description = "Top médicaments par quantité")
    List<DrugStat> topDrugs,

    @Schema(description = "Médicaments proches de péremption")
    List<ExpirationAlert> expirationAlerts,

    @Schema(description = "Évolution temporelle (par jour/mois)")
    List<TimelineStat> timelineStats,

    @Schema(description = "Période analysée")
    Period period

) implements Serializable {

    public record GlobalKpi(
        String totalStockItems,
        double totalQuantity,
        double totalAmount,
        double averageStockAmount,
        double maxStockAmount,
        double minStockAmount
    ) {}

    public record StatusStat(
        String status,
        String count,
        double totalQuantity,
        double totalAmount,
        double percentage
    ) {}

    public record PharmaStat(
        String pharmaCode,
        String pharmaName,
        String itemCount,
        double totalQuantity,
        double totalAmount,
        double percentageOfTotal
    ) {}

    public record DrugStat(
        String drugCode,
        String drugName,
        double totalQuantity,
        double totalAmount,
        String itemCount
    ) {}

    public record ExpirationAlert(
        String drugCode,
        String drugName,
        String expiration,
        String expirationStatus,
        double quantity,
        double amount
    ) {}

    public record TimelineStat(
        String period,
        String itemCount,
        double totalQuantity,
        double totalAmount
    ) {}

    public record Period(
        String dateDebut,
        String dateFin,
        String daysCount
    ) {}
}
