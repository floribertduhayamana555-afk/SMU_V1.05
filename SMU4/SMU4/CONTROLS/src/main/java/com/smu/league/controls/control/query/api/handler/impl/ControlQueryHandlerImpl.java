package com.smu.league.controls.control.query.api.handler.impl;

import com.smu.league.controls.control.query.api.response.ControlAnalyseResponse;
import com.smu.league.feign.common.CONTROL_TYPE;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.controls.control.core.model.Control;
import com.smu.league.controls.control.query.api.handler.ControlQueryHandler;
import com.smu.league.controls.control.query.api.repository.ControlRepository;
import com.smu.league.controls.control.query.api.response.ControlResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@AllArgsConstructor
public class ControlQueryHandlerImpl implements ControlQueryHandler {
    private final ControlRepository controlRepository;

    @Override
    public Flux<ControlResponse> findAll() {
        return controlRepository.findByCodeDesc()
                .flatMap(control -> Mono.just(getControl(control)));
    }

    @Override
    public Mono<ControlResponse> findByCode(GetByCodeQuery query) {
        return controlRepository.findByControlCode(query.code())
                .flatMap(control -> Mono.just(getControl(control)));
    }

    private ControlResponse getControl(Control control) {
        return new ControlResponse(
                control.getControlId(),
                control.getControlCode(),
                control.getControlName(),
                CONTROL_TYPE.getName(control.getControlType()),
                control.getControlStatus(),
                control.getPeriodMonth(),
                control.getPeriodYear(),
                control.getPeriodStart(),
                control.getPeriodEnd(),
                control.getPharmacyCode(),
                control.getPharmacyName(),
                control.getUserName(),
                control.getTotalPurchaseAmount(),
                control.getTotalPurchaseCount(),
                control.getTotalPurchasePaid(),
                control.getTotalPurchaseDue(),
                control.getTotalSaleAmount(),
                control.getTotalSaleCount(),
                control.getTotalSalePaid(),
                control.getTotalSaleDue(),
                control.getTotalStockValue(),
                control.getTotalStockQuantity(),
                control.getStockAlertCount(),
                control.getExpiredDrugCount(),
                control.getNearExpiryDrugCount(),
                control.getTotalExpenseAmount(),
                control.getTotalExpenseQty(),
                control.getTotalDepositAmount(),
                control.getTotalWithdrawAmount(),
                control.getCashBalance(),
                control.getBankBalance(),
                control.getGrossMargin(),
                control.getNetResult(),
                control.getLossAmount(),
                control.getIncidentCount(),
                control.getCrashCount(),
                control.getControlDate(),
                control.getValidatedBy(),
                control.getValidatedAt(),
                control.getObservation(),
                control.getStatus(),
                control.getLogCreatedAt(),
                control.getLogCreatedDate(),
                control.getLogCreatedMonth(),
                control.getLogCreatedYear()
        );
    }



//@Override
//public Mono<ControlAnalyseResponse> analyse(GetByAnalysisQuery query) {
//        String groupBy = "day";
//
//        String csFilter = (query.status() != null && !query.status().isEmpty()) ? query.status() : null;
//        String ctFilter = null;
//        String userNameFilter = (query.username() != null && !query.username().isEmpty()) ? query.username() : null;
//        String pFilter = (query.pharmacyCode() != null && !query.pharmacyCode().isEmpty()) ? query.pharmacyCode() : null;
//
//        // 1. Lancement en parallèle
//        Mono<ControlAnalyseResponse.GlobalKpi> globalKpiMono = controlRepository.getGlobalKpi(csFilter, ctFilter, pFilter, userNameFilter, query.start(), query.end());
//        Mono<List<ControlAnalyseResponse.StatusStat>> statusStatsMono = controlRepository.getStatusStats(csFilter, ctFilter, pFilter, userNameFilter, query.start(), query.end()).collectList();
//        Mono<List<ControlAnalyseResponse.TypeStat>> typeStatsMono = controlRepository.getTypeStats(csFilter, ctFilter, pFilter, userNameFilter, query.start(), query.end()).collectList();
//        Mono<List<ControlAnalyseResponse.PharmaStat>> pharmaStatsMono = controlRepository.getTopPharmas(csFilter, ctFilter, pFilter, userNameFilter, query.start(), query.end()).collectList();
//        Mono<List<ControlAnalyseResponse.TimelineStat>> timelineStatsMono = controlRepository.getTimelineStats(groupBy, csFilter, ctFilter, pFilter, userNameFilter, query.start(), query.end()).collectList();
//
//        // 2. Max par granularité
//        Mono<ControlAnalyseResponse.GranularityStat> maxDayMono = controlRepository.getMaxRecordByFormat("YYYY-MM-DD", csFilter, ctFilter, pFilter, userNameFilter, query.start(), query.end())
//                .defaultIfEmpty(new ControlAnalyseResponse.GranularityStat("-", 0.0, "0"));
//        Mono<ControlAnalyseResponse.GranularityStat> maxWeekMono = controlRepository.getMaxRecordByFormat("IYYY-IW", csFilter, ctFilter, pFilter, userNameFilter, query.start(), query.end())
//                .defaultIfEmpty(new ControlAnalyseResponse.GranularityStat("-", 0.0, "0"));
//        Mono<ControlAnalyseResponse.GranularityStat> maxMonthMono = controlRepository.getMaxRecordByFormat("YYYY-MM", csFilter, ctFilter, pFilter, userNameFilter, query.start(), query.end())
//                .defaultIfEmpty(new ControlAnalyseResponse.GranularityStat("-", 0.0, "0"));
//        Mono<ControlAnalyseResponse.GranularityStat> maxYearMono = controlRepository.getMaxRecordByFormat("YYYY", csFilter, ctFilter, pFilter, userNameFilter, query.start(), query.end())
//                .defaultIfEmpty(new ControlAnalyseResponse.GranularityStat("-", 0.0, "0"));
//
//        // 3. Assemblage (9 sources)
//        return Mono.zip(
//                objects -> {
//                    ControlAnalyseResponse.GlobalKpi globalKpi = (ControlAnalyseResponse.GlobalKpi) objects[0];
//                    List<ControlAnalyseResponse.StatusStat> statusStats = (List<ControlAnalyseResponse.StatusStat>) objects[1];
//                    List<ControlAnalyseResponse.TypeStat> typeStats = (List<ControlAnalyseResponse.TypeStat>) objects[2];
//                    List<ControlAnalyseResponse.PharmaStat> pharmaStats = (List<ControlAnalyseResponse.PharmaStat>) objects[3];
//                    List<ControlAnalyseResponse.TimelineStat> timelineStats = (List<ControlAnalyseResponse.TimelineStat>) objects[4];
//                    ControlAnalyseResponse.GranularityStat maxDay = (ControlAnalyseResponse.GranularityStat) objects[5];
//                    ControlAnalyseResponse.GranularityStat maxWeek = (ControlAnalyseResponse.GranularityStat) objects[6];
//                    ControlAnalyseResponse.GranularityStat maxMonth = (ControlAnalyseResponse.GranularityStat) objects[7];
//                    ControlAnalyseResponse.GranularityStat maxYear = (ControlAnalyseResponse.GranularityStat) objects[8];
//
//                    // Calcul des pourcentages
//                    long totalControls = globalKpi.totalcontrols() != null ? Long.parseLong(globalKpi.totalcontrols()) : 0L;
//                    List<ControlAnalyseResponse.StatusStat> statusStatsCalc = calculateStatusPercentages(statusStats, totalControls);
//                    List<ControlAnalyseResponse.TypeStat> typeStatsCalc = calculateTypePercentages(typeStats, totalControls);
//                    List<ControlAnalyseResponse.PharmaStat> pharmaStatsCalc = calculatePharmaPercentages(pharmaStats, globalKpi.totalnetresult());
//
//                    ControlAnalyseResponse.MaxRecordsByGranularity maxRecords =
//                            new ControlAnalyseResponse.MaxRecordsByGranularity(maxDay, maxWeek, maxMonth, maxYear);
//                    ControlAnalyseResponse.Period period = calculatePeriod(query.start(), query.end());
//
//                    return new ControlAnalyseResponse(
//                            globalKpi, statusStatsCalc, typeStatsCalc, pharmaStatsCalc,
//                            timelineStats, maxRecords, period
//                    );
//                },
//                globalKpiMono, statusStatsMono, typeStatsMono, pharmaStatsMono,
//                timelineStatsMono, maxDayMono, maxWeekMono, maxMonthMono, maxYearMono
//        );
//    }
//
//    private List<ControlAnalyseResponse.StatusStat> calculateStatusPercentages(List<ControlAnalyseResponse.StatusStat> list, long totalControls) {
//        return list.stream().map(item -> {
//            long itemCount = item.count() != null ? Long.parseLong(item.count()) : 0L;
//            double percentage = totalControls == 0 ? 0 : (itemCount / (double) totalControls) * 100;
//            return new ControlAnalyseResponse.StatusStat(item.controlstatus(), item.count(), item.totalnetresult(), percentage);
//        }).toList();
//    }
//
//    private List<ControlAnalyseResponse.TypeStat> calculateTypePercentages(List<ControlAnalyseResponse.TypeStat> list, long totalControls) {
//        return list.stream().map(item -> {
//            long itemCount = item.count() != null ? Long.parseLong(item.count()) : 0L;
//            double percentage = totalControls == 0 ? 0 : (itemCount / (double) totalControls) * 100;
//            return new ControlAnalyseResponse.TypeStat(
//                    item.controltype(), item.count(), item.totalnetresult(), item.avggrossmargin(), percentage);
//        }).toList();
//    }
//
//    private List<ControlAnalyseResponse.PharmaStat> calculatePharmaPercentages(List<ControlAnalyseResponse.PharmaStat> list, Double totalNetResult) {
//        double total = totalNetResult != null ? Math.abs(totalNetResult) : 0;
//        return list.stream().map(item -> {
//            double itemVal = item.totalnetresult() != null ? Math.abs(item.totalnetresult()) : 0;
//            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
//            return new ControlAnalyseResponse.PharmaStat(
//                    item.pharmcode(), item.pharmaname(), item.controlcount(),
//                    item.totalsaleamount(), item.totalnetresult(), item.totallossamount(), percentage);
//        }).toList();
//    }
//
//    private ControlAnalyseResponse.Period calculatePeriod(String start, String end) {
//        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
//        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
//        long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;
//        return new ControlAnalyseResponse.Period(start, end, String.valueOf(daysCount));
//    }

}
