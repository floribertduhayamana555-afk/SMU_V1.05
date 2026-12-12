package com.smu.league.purchase.purchaseinvoice.query.api.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

@Schema(name = "PurchaseAnalyseResponse")
public record PurchaseAnalyseResponse(
        @Schema(description = "KPIs globaux des achats") GlobalKpi globalKpi,
        @Schema(description = "Analyse par statut") List<StatusStat> statusStats,
        @Schema(description = "Top pharmacies par montant d'achat") List<PharmaStat> topPharmas,
        @Schema(description = "Top fournisseurs par montant d'achat") List<SupplierStat> topSuppliers,
        @Schema(description = "Top familles de produits") List<FamilyStat> topFamilies,
        @Schema(description = "Évolution temporelle") List<TimelineStat> timelineStats,
        @Schema(description = "Records maximaux par granularité") MaxRecordsByGranularity maxRecords,
        @Schema(description = "Période analysée") Period period
) implements Serializable {

    public record GlobalKpi(
            @JsonProperty("totalLines") String totallines,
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
            @JsonProperty("pharmacyCode") String pharmcode,
            @JsonProperty("pharmacyName") String pharmaname,
            @JsonProperty("purchaseCount") String purchasecount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record SupplierStat(
            @JsonProperty("supplierCode") String suppliercode,
            @JsonProperty("supplierName") String suppliername,
            @JsonProperty("purchaseCount") String purchasecount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record FamilyStat(
            @JsonProperty("familyCode") String familycode,
            @JsonProperty("familyName") String familyname,
            @JsonProperty("purchaseCount") String purchasecount,
            @JsonProperty("totalAmount") Double totalamount,
            @JsonProperty("percentageOfTotal") Double percentageoftotal
    ) {}

    public record TimelineStat(
            @JsonProperty("period") String period,
            @JsonProperty("purchaseCount") String purchasecount,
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
            @JsonProperty("purchaseCount") String purchasecount
    ) {}

    public record Period(
            @JsonProperty("dateDebut") String datedebut,
            @JsonProperty("dateFin") String datefin,
            @JsonProperty("daysCount") String dayscount
    ) {}
}