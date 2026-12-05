package com.smu.league.purchase.purchaseinvoice.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

@Schema(name = "PurchaseAnalyseResponse")
public record PurchaseAnalyseResponse(

    @Schema(description = "KPIs globaux de la période")
    GlobalKpi globalKpi,

    @Schema(description = "Analyse par statut")
    List<StatusStat> statusStats,

    @Schema(description = "Top fournisseurs par montant")
    List<SupplierStat> topSuppliers,

    @Schema(description = "Top produits pharmaceutiques")
    List<PharmaStat> topPharmas,

    @Schema(description = "Répartition par famille")
    List<FamilyStat> familyStats,

    @Schema(description = "Répartition par type")
    List<TypeStat> typeStats,

    @Schema(description = "Répartition par unité")
    List<UnitStat> unitStats,

    @Schema(description = "Répartition par conditionnement")
    List<PackageStat> packageStats,

    @Schema(description = "Évolution temporelle (par jour/mois)")
    List<TimelineStat> timelineStats,

    @Schema(description = "Top médicaments par quantité")
    List<DrugStat> topDrugs,

    @Schema(description = "Médicaments proches de péremption")
    List<ExpirationAlert> expirationAlerts,

    @Schema(description = "Période analysée")
    Period period

) implements Serializable {

    // ============ Sous-records ============

    public record GlobalKpi(
        String totalInvoices,
        String totalDetLines,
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
        double percentage
    ) {}

    public record SupplierStat(
        String supplierCode,
        String supplierName,
        String invoiceCount,
        double totalAmount,
        double totalQuantity,
        double percentageOfTotal
    ) {}

    public record PharmaStat(
        String pharmaCode,
        String pharmaName,
        String lineCount,
        double totalAmount,
        double totalQuantity,
        double percentageOfTotal
    ) {}

    public record FamilyStat(
        String familyCode,
        String familyName,
        String lineCount,
        double totalAmount,
        double percentageOfTotal
    ) {}

    public record TypeStat(
        String typeCode,
        String typeName,
        String lineCount,
        double totalAmount,
        double percentageOfTotal
    ) {}

    public record UnitStat(
        String unitCode,
        String unitName,
        String lineCount,
        double totalQuantity
    ) {}

    public record PackageStat(
        String packageCode,
        String packageName,
        String lineCount,
        double totalQuantity
    ) {}

    public record TimelineStat(
        String period,
        String invoiceCount,
        double totalAmount,
        double totalQuantity
    ) {}

    public record DrugStat(
        String drugCode,
        String drugName,
        double totalQuantity,
        double totalAmount,
        double pa,
        String lineCount
    ) {}

    public record ExpirationAlert(
        String drugCode,
        String drugName,
        String lot,
        String expiration,
        String expirationStatus,
        double quantity,
        String supplierName
    ) {}

    public record Period(
        String dateDebut,
        String dateFin,
        String daysCount
    ) {}
}