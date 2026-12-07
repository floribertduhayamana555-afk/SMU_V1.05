package com.smu.league.closure.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

@Schema(name = "ClosureAnalyseResponse")
public record ClosureAnalyseResponse(

    @Schema(description = "KPIs globaux de la période")
    GlobalKpi globalKpi,

    @Schema(description = "Analyse par statut")
    List<StatusStat> statusStats,

    @Schema(description = "Top pharmacies par montant de clôtures")
    List<PharmaStat> topPharmas,

    @Schema(description = "Évolution temporelle (par jour/mois)")
    List<TimelineStat> timelineStats,

    @Schema(description = "Période analysée")
    Period period

) implements Serializable {

    public record GlobalKpi(
        String totalClosures,
        double totalAmount,
        double totalPhysicalAmount,
        double totalPerte,
        double totalExcess,
        double averageClosureAmount,
        double maxClosureAmount,
        double minClosureAmount
    ) {}

    public record StatusStat(
        String status,
        String count,
        double totalAmount,
        double totalPhysicalAmount,
        double totalPerte,
        double totalExcess,
        double percentage
    ) {}

    public record PharmaStat(
        String pharmaCode,
        String pharmaName,
        String closureCount,
        double totalAmount,
        double totalPhysicalAmount,
        double totalPerte,
        double totalExcess,
        double percentageOfTotal
    ) {}

    public record TimelineStat(
        String period,
        String closureCount,
        double totalAmount,
        double totalPhysicalAmount,
        double totalPerte,
        double totalExcess
    ) {}

    public record Period(
        String dateDebut,
        String dateFin,
        String daysCount
    ) {}
}
