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

    @Schema(description = "Évolution temporelle (dynamique selon groupBy)")
    List<TimelineStat> timelineStats,

    @Schema(description = "Records maximaux par granularité (KPIs avancés)")
    MaxRecordsByGranularity maxRecords,

    @Schema(description = "Période analysée")
    Period period

) implements Serializable {

    public record GlobalKpi(
        String totalinvoices,
        Double totalamount,
        Double totalquantity,
        Double averageinvoiceamount,
        Double maxinvoiceamount,
        Double mininvoiceamount
    ) {}

    public record StatusStat(
        String status,
        String count,
        Double totalamount,
        Double totalquantity,
        Double percentage
    ) {}

    public record PharmaStat(
        String pharmacode,
        String pharmaname,
        String invoicecount,
        Double totalamount,
        Double totalquantity,
        Double percentageoftotal
    ) {}

    public record DrugStat(
        String drugcode,
        String drugname,
        Double totalquantity,
        Double totalamount,
        String invoicecount,
        Double percentageoftotal
    ) {}

    public record TimelineStat(
        String period,
        String invoicecount,
        Double totalamount,
        Double totalquantity
    ) {}

    public record MaxRecordsByGranularity(
        GranularityStat day,
        GranularityStat week,
        GranularityStat month,
        GranularityStat year
    ) {}

    public record GranularityStat(
        String period,
        Double maxamount,
        String invoicecount
    ) {}

    public record Period(
        String dateDebut,
        String dateFin,
        String daysCount
    ) {}
}
