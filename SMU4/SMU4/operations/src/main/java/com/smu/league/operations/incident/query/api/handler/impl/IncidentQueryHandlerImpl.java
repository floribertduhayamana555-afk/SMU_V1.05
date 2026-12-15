package com.smu.league.operations.incident.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.operations.incident.core.model.Incident;
import com.smu.league.operations.incident.query.api.handler.IncidentQueryHandler;
import com.smu.league.operations.incident.query.api.repository.IncidentRepository;
import com.smu.league.operations.incident.query.api.response.IncidentResponse;
import com.smu.league.operations.query.api.response.IncidentAnalyseResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class IncidentQueryHandlerImpl implements IncidentQueryHandler {

    private final IncidentRepository incidentRepository;

    @Override
    public Flux<IncidentResponse> getAllIncidents() {
        return incidentRepository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<IncidentResponse> getIncidentByCode(GetByCodeQuery query) {
        return incidentRepository.findByIncidentCode(query.code()).map(this::toResponse);
    }

    @Override
    public Flux<IncidentResponse> searchByName(String name) {
        return incidentRepository.findByIncidentNameContainingIgnoreCase(name).map(this::toResponse);
    }


    @Override
    public Mono<IncidentAnalyseResponse> analyse(GetByAnalysisQuery query) {
            String groupBy = "day";

            String sFilter = (query.status() != null && !query.status().isEmpty()) ? query.status() : null;
            String uFilter = (query.username() != null && !query.username().isEmpty()) ? query.username() : null;
            String pFilter = (query.pharmacyCode() != null && !query.pharmacyCode().isEmpty()) ? query.pharmacyCode() : null;

            // 1. Lancement en parallèle
            Mono<IncidentAnalyseResponse.GlobalKpi> globalKpiMono = incidentRepository.getGlobalKpi(sFilter, uFilter, pFilter, query.start(), query.end());
            Mono<List<IncidentAnalyseResponse.StatusStat>> statusStatsMono = incidentRepository.getStatusStats(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
            Mono<List<IncidentAnalyseResponse.PharmaStat>> pharmaStatsMono = incidentRepository.getTopPharmas(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
            Mono<List<IncidentAnalyseResponse.UserStat>> userStatsMono = incidentRepository.getTopUsers(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
            Mono<List<IncidentAnalyseResponse.ProductStat>> productStatsMono = incidentRepository.getTopProducts(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
            Mono<List<IncidentAnalyseResponse.TimelineStat>> timelineStatsMono = incidentRepository.getTimelineStats(groupBy, sFilter, uFilter, pFilter, query.start(), query.end()).collectList();

            // 2. Max par granularité
            Mono<IncidentAnalyseResponse.GranularityStat> maxDayMono = incidentRepository.getMaxRecordByFormat("YYYY-MM-DD", sFilter, uFilter, pFilter, query.start(), query.end())
                    .defaultIfEmpty(new IncidentAnalyseResponse.GranularityStat("-", 0.0, "0"));
            Mono<IncidentAnalyseResponse.GranularityStat> maxWeekMono = incidentRepository.getMaxRecordByFormat("IYYY-IW", sFilter, uFilter, pFilter, query.start(), query.end())
                    .defaultIfEmpty(new IncidentAnalyseResponse.GranularityStat("-", 0.0, "0"));
            Mono<IncidentAnalyseResponse.GranularityStat> maxMonthMono = incidentRepository.getMaxRecordByFormat("YYYY-MM", sFilter, uFilter, pFilter, query.start(), query.end())
                    .defaultIfEmpty(new IncidentAnalyseResponse.GranularityStat("-", 0.0, "0"));
            Mono<IncidentAnalyseResponse.GranularityStat> maxYearMono = incidentRepository.getMaxRecordByFormat("YYYY", sFilter, uFilter, pFilter, query.start(), query.end())
                    .defaultIfEmpty(new IncidentAnalyseResponse.GranularityStat("-", 0.0, "0"));

            // 3. Assemblage (10 sources)
            return Mono.zip(
                    objects -> {
                        IncidentAnalyseResponse.GlobalKpi globalKpi = (IncidentAnalyseResponse.GlobalKpi) objects[0];
                        List<IncidentAnalyseResponse.StatusStat> statusStats = (List<IncidentAnalyseResponse.StatusStat>) objects[1];
                        List<IncidentAnalyseResponse.PharmaStat> pharmaStats = (List<IncidentAnalyseResponse.PharmaStat>) objects[2];
                        List<IncidentAnalyseResponse.UserStat> userStats = (List<IncidentAnalyseResponse.UserStat>) objects[3];
                        List<IncidentAnalyseResponse.ProductStat> productStats = (List<IncidentAnalyseResponse.ProductStat>) objects[4];
                        List<IncidentAnalyseResponse.TimelineStat> timelineStats = (List<IncidentAnalyseResponse.TimelineStat>) objects[5];
                        IncidentAnalyseResponse.GranularityStat maxDay = (IncidentAnalyseResponse.GranularityStat) objects[6];
                        IncidentAnalyseResponse.GranularityStat maxWeek = (IncidentAnalyseResponse.GranularityStat) objects[7];
                        IncidentAnalyseResponse.GranularityStat maxMonth = (IncidentAnalyseResponse.GranularityStat) objects[8];
                        IncidentAnalyseResponse.GranularityStat maxYear = (IncidentAnalyseResponse.GranularityStat) objects[9];

                        List<IncidentAnalyseResponse.StatusStat> statusStatsCalc = calculateStatusPercentages(statusStats, globalKpi.totalamount());
                        List<IncidentAnalyseResponse.PharmaStat> pharmaStatsCalc = calculatePharmaPercentages(pharmaStats, globalKpi.totalamount());
                        List<IncidentAnalyseResponse.UserStat> userStatsCalc = calculateUserPercentages(userStats, globalKpi.totalamount());
                        List<IncidentAnalyseResponse.ProductStat> productStatsCalc = calculateProductPercentages(productStats, globalKpi.totalamount());

                        IncidentAnalyseResponse.MaxRecordsByGranularity maxRecords =
                                new IncidentAnalyseResponse.MaxRecordsByGranularity(maxDay, maxWeek, maxMonth, maxYear);
                        IncidentAnalyseResponse.Period period = calculatePeriod(query.start(), query.end());

                        return new IncidentAnalyseResponse(
                                globalKpi, statusStatsCalc, pharmaStatsCalc, userStatsCalc, productStatsCalc,
                                timelineStats, maxRecords, period
                        );
                    },
                    globalKpiMono, statusStatsMono, pharmaStatsMono, userStatsMono, productStatsMono,
                    timelineStatsMono, maxDayMono, maxWeekMono, maxMonthMono, maxYearMono
            );
        }

        private List<IncidentAnalyseResponse.StatusStat> calculateStatusPercentages(List<IncidentAnalyseResponse.StatusStat> list, Double totalAmount) {
            double total = totalAmount != null ? totalAmount : 0;
            return list.stream().map(item -> {
                double itemVal = item.totalamount() != null ? item.totalamount() : 0;
                double percentage = total == 0 ? 0 : (itemVal / total) * 100;
                return new IncidentAnalyseResponse.StatusStat(item.status(), item.count(), item.totalamount(), percentage);
            }).toList();
        }

        private List<IncidentAnalyseResponse.PharmaStat> calculatePharmaPercentages(List<IncidentAnalyseResponse.PharmaStat> list, Double totalAmount) {
            double total = totalAmount != null ? totalAmount : 0;
            return list.stream().map(item -> {
                double itemVal = item.totalamount() != null ? item.totalamount() : 0;
                double percentage = total == 0 ? 0 : (itemVal / total) * 100;
                return new IncidentAnalyseResponse.PharmaStat(
                        item.pharmcode(), item.pharmaname(), item.incidentcount(), item.totalamount(), percentage);
            }).toList();
        }

        private List<IncidentAnalyseResponse.UserStat> calculateUserPercentages(List<IncidentAnalyseResponse.UserStat> list, Double totalAmount) {
            double total = totalAmount != null ? totalAmount : 0;
            return list.stream().map(item -> {
                double itemVal = item.totalamount() != null ? item.totalamount() : 0;
                double percentage = total == 0 ? 0 : (itemVal / total) * 100;
                return new IncidentAnalyseResponse.UserStat(
                        item.username(), item.incidentcount(), item.totalamount(), percentage);
            }).toList();
        }

        private List<IncidentAnalyseResponse.ProductStat> calculateProductPercentages(List<IncidentAnalyseResponse.ProductStat> list, Double totalAmount) {
            double total = totalAmount != null ? totalAmount : 0;
            return list.stream().map(item -> {
                double itemVal = item.totalamount() != null ? item.totalamount() : 0;
                double percentage = total == 0 ? 0 : (itemVal / total) * 100;
                return new IncidentAnalyseResponse.ProductStat(
                        item.productcode(), item.productname(), item.incidentcount(), item.totalquantity(), item.totalamount(), percentage);
            }).toList();
        }

        private IncidentAnalyseResponse.Period calculatePeriod(String start, String end) {
            LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
            LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
            long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;
            return new IncidentAnalyseResponse.Period(start, end, String.valueOf(daysCount));
        }


    private IncidentResponse toResponse(Incident t) {
        return new IncidentResponse(
                t.getIncidentId(),
                t.getIncidentCode(),
                t.getIncidentName(),
                t.getProductCode(),
                t.getProductName(),
                t.getQty(),
                t.getPrice(),
                t.getAmount(),
                t.getRecordDate(),
                t.getPharmaCode(),
                t.getPharmaName(),
                t.getUsername(),
                t.getStatus(),
                t.getCreatedDate(),
                t.getCreatedAt(),
                t.getCreatedMonth(),
                t.getCreatedYear()
        );
    }
}
