package com.smu.league.invoice.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

@Schema(name = "InvoiceAnalyseResponse")
public record InvoiceAnalyseResponse(

    @Schema(description = "KPIs globaux de la période")
    GlobalKpi globalKpi,

    @Schema(description = "Analyse par statut")
    List<StatusStat> statusStats,

    @Schema(description = "Top pharmacies par montant de ventes")
    List<PharmaStat> topPharmas,

    @Schema(description = "Top produits par quantité vendue")
    List<DrugStat> topDrugs,

    @Schema(description = "Évolution temporelle (par jour/mois)")
    List<TimelineStat> timelineStats,

    @Schema(description = "Période analysée")
    Period period

) implements Serializable {

    public record GlobalKpi(
        String totalInvoices,
        double totalAmount,
        double totalQuantity,
        double averageInvoiceAmount,
        double maxInvoiceAmount,
        double minInvoiceAmount
    ) {}

    public record StatusStat(
        String status,
        String count,
        double totalAmount,
        double totalQuantity,
        double percentage
    ) {}

    public record PharmaStat(
        String pharmaCode,
        String pharmaName,
        String invoiceCount,
        double totalAmount,
        double totalQuantity,
        double percentageOfTotal
    ) {}

    public record DrugStat(
        String drugCode,
        String drugName,
        double totalQuantity,
        double totalAmount,
        String invoiceCount
    ) {}

    public record TimelineStat(
        String period,
        String invoiceCount,
        double totalAmount,
        double totalQuantity
    ) {}

    public record Period(
        String dateDebut,
        String dateFin,
        String daysCount
    ) {}
}
