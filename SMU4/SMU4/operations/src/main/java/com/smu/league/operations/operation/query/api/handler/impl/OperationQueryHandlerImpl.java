package com.smu.league.operations.operation.query.api.handler.impl;

import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.operations.operation.core.model.Operation;
import com.smu.league.operations.operation.query.api.handler.OperationQueryHandler;
import com.smu.league.operations.operation.query.api.repository.OperationRepository;
import com.smu.league.operations.operation.query.api.response.OperationResponse;
import com.smu.league.operations.query.api.response.OperationAnalyseResponse;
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
public class OperationQueryHandlerImpl implements OperationQueryHandler {

    private final OperationRepository operationRepository;

    @Override
    public Flux<OperationResponse> getAllOperations() {
        return operationRepository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<OperationResponse> getOperationByCode(GetByCodeQuery query) {
        return operationRepository.findByOperationCode(query.code()).map(this::toResponse);
    }

    @Override
    public Flux<OperationResponse> searchByName(String name) {
        return operationRepository.findByOperationNameContainingIgnoreCase(name).map(this::toResponse);
    }

    private OperationResponse toResponse(Operation t) {
        return new OperationResponse(
                t.getOperationId(),
                t.getOperationCode(),
                OPERATION_NAMES.getNameByCode(t.getOperationName()),
                t.getOldValue(),
                t.getNewValue(),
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

    @Override


        public Mono<OperationAnalyseResponse> analyse(GetByAnalysisQuery query) {
            String groupBy = "day";

            String sFilter = (query.status() != null && !query.status().isEmpty()) ? query.status() : null;
            String uFilter = (query.username() != null && !query.username().isEmpty()) ? query.username() : null;
            String pFilter = (query.pharmacyCode() != null && !query.pharmacyCode().isEmpty()) ? query.pharmacyCode() : null;

            // 1. Lancement en parallèle
            Mono<OperationAnalyseResponse.GlobalKpiSql> globalKpiSqlMono = operationRepository.getGlobalKpi(sFilter, uFilter, pFilter, query.start(), query.end());
            Mono<List<OperationAnalyseResponse.StatusStat>> statusStatsMono = operationRepository.getStatusStats(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
            Mono<List<OperationAnalyseResponse.TypeStat>> typeStatsMono = operationRepository.getTypeStats(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
            Mono<List<OperationAnalyseResponse.PharmaStat>> pharmaStatsMono = operationRepository.getTopPharmas(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
            Mono<List<OperationAnalyseResponse.UserStat>> userStatsMono = operationRepository.getTopUsers(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
            Mono<List<OperationAnalyseResponse.TimelineStat>> timelineStatsMono = operationRepository.getTimelineStats(groupBy, sFilter, uFilter, pFilter, query.start(), query.end()).collectList();

            // 2. Max par granularité
            Mono<OperationAnalyseResponse.GranularityStat> maxDayMono = operationRepository.getMaxRecordByFormat("YYYY-MM-DD", sFilter, uFilter, pFilter, query.start(), query.end())
                    .defaultIfEmpty(new OperationAnalyseResponse.GranularityStat("-", "0"));
            Mono<OperationAnalyseResponse.GranularityStat> maxWeekMono = operationRepository.getMaxRecordByFormat("IYYY-IW", sFilter, uFilter, pFilter, query.start(), query.end())
                    .defaultIfEmpty(new OperationAnalyseResponse.GranularityStat("-", "0"));
            Mono<OperationAnalyseResponse.GranularityStat> maxMonthMono = operationRepository.getMaxRecordByFormat("YYYY-MM", sFilter, uFilter, pFilter, query.start(), query.end())
                    .defaultIfEmpty(new OperationAnalyseResponse.GranularityStat("-", "0"));
            Mono<OperationAnalyseResponse.GranularityStat> maxYearMono = operationRepository.getMaxRecordByFormat("YYYY", sFilter, uFilter, pFilter, query.start(), query.end())
                    .defaultIfEmpty(new OperationAnalyseResponse.GranularityStat("-", "0"));

            // 3. Assemblage (10 sources)
            return Mono.zip(
                    objects -> {
                        OperationAnalyseResponse.GlobalKpiSql globalKpiSql = (OperationAnalyseResponse.GlobalKpiSql) objects[0];
                        List<OperationAnalyseResponse.StatusStat> statusStats = (List<OperationAnalyseResponse.StatusStat>) objects[1];
                        List<OperationAnalyseResponse.TypeStat> typeStats = (List<OperationAnalyseResponse.TypeStat>) objects[2];
                        List<OperationAnalyseResponse.PharmaStat> pharmaStats = (List<OperationAnalyseResponse.PharmaStat>) objects[3];
                        List<OperationAnalyseResponse.UserStat> userStats = (List<OperationAnalyseResponse.UserStat>) objects[4];
                        List<OperationAnalyseResponse.TimelineStat> timelineStats = (List<OperationAnalyseResponse.TimelineStat>) objects[5];
                        OperationAnalyseResponse.GranularityStat maxDay = (OperationAnalyseResponse.GranularityStat) objects[6];
                        OperationAnalyseResponse.GranularityStat maxWeek = (OperationAnalyseResponse.GranularityStat) objects[7];
                        OperationAnalyseResponse.GranularityStat maxMonth = (OperationAnalyseResponse.GranularityStat) objects[8];
                        OperationAnalyseResponse.GranularityStat maxYear = (OperationAnalyseResponse.GranularityStat) objects[9];

                        long totalOperations = globalKpiSql.totaloperations() != null ? Long.parseLong(globalKpiSql.totaloperations()) : 0L;

                        // Calcul du nombre d'opérations par jour
                        LocalDate startDate = LocalDate.parse(query.start(), DateTimeFormatter.ISO_LOCAL_DATE);
                        LocalDate endDate = LocalDate.parse(query.end(), DateTimeFormatter.ISO_LOCAL_DATE);
                        long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;
                        double operationsPerDay = daysCount > 0 ? (double) totalOperations / daysCount : 0;

                        // Construction du GlobalKpi final
                        OperationAnalyseResponse.GlobalKpi globalKpi = new OperationAnalyseResponse.GlobalKpi(
                                globalKpiSql.totaloperations(),
                                globalKpiSql.uniqueusers(),
                                globalKpiSql.uniquepharmas(),
                                operationsPerDay
                        );

                        List<OperationAnalyseResponse.StatusStat> statusStatsCalc = calculateStatusPercentages(statusStats, totalOperations);
                        List<OperationAnalyseResponse.TypeStat> typeStatsCalc = calculateTypePercentages(typeStats, totalOperations);
                        List<OperationAnalyseResponse.PharmaStat> pharmaStatsCalc = calculatePharmaPercentages(pharmaStats, totalOperations);
                        List<OperationAnalyseResponse.UserStat> userStatsCalc = calculateUserPercentages(userStats, totalOperations);

                        OperationAnalyseResponse.MaxRecordsByGranularity maxRecords =
                                new OperationAnalyseResponse.MaxRecordsByGranularity(maxDay, maxWeek, maxMonth, maxYear);
                        OperationAnalyseResponse.Period period = calculatePeriod(query.start(), query.end());

                        return new OperationAnalyseResponse(
                                globalKpi, statusStatsCalc, typeStatsCalc, pharmaStatsCalc, userStatsCalc,
                                timelineStats, maxRecords, period
                        );
                    },
                    globalKpiSqlMono, statusStatsMono, typeStatsMono, pharmaStatsMono, userStatsMono,
                    timelineStatsMono, maxDayMono, maxWeekMono, maxMonthMono, maxYearMono
            );
        }

        private List<OperationAnalyseResponse.StatusStat> calculateStatusPercentages(List<OperationAnalyseResponse.StatusStat> list, long totalOperations) {
            return list.stream().map(item -> {
                long itemCount = item.count() != null ? Long.parseLong(item.count()) : 0L;
                double percentage = totalOperations == 0 ? 0 : (itemCount / (double) totalOperations) * 100;
                return new OperationAnalyseResponse.StatusStat(item.status(), item.count(), percentage);
            }).toList();
        }

        private List<OperationAnalyseResponse.TypeStat> calculateTypePercentages(List<OperationAnalyseResponse.TypeStat> list, long totalOperations) {
            return list.stream().map(item -> {
                long itemCount = item.count() != null ? Long.parseLong(item.count()) : 0L;
                double percentage = totalOperations == 0 ? 0 : (itemCount / (double) totalOperations) * 100;
                return new OperationAnalyseResponse.TypeStat(item.operationname(), item.count(), percentage);
            }).toList();
        }

        private List<OperationAnalyseResponse.PharmaStat> calculatePharmaPercentages(List<OperationAnalyseResponse.PharmaStat> list, long totalOperations) {
            return list.stream().map(item -> {
                long itemCount = item.operationcount() != null ? Long.parseLong(item.operationcount()) : 0L;
                double percentage = totalOperations == 0 ? 0 : (itemCount / (double) totalOperations) * 100;
                return new OperationAnalyseResponse.PharmaStat(
                        item.pharmcode(), item.pharmaname(), item.operationcount(), percentage);
            }).toList();
        }

        private List<OperationAnalyseResponse.UserStat> calculateUserPercentages(List<OperationAnalyseResponse.UserStat> list, long totalOperations) {
            return list.stream().map(item -> {
                long itemCount = item.operationcount() != null ? Long.parseLong(item.operationcount()) : 0L;
                double percentage = totalOperations == 0 ? 0 : (itemCount / (double) totalOperations) * 100;
                return new OperationAnalyseResponse.UserStat(
                        item.username(), item.operationcount(), percentage);
            }).toList();
        }

        private OperationAnalyseResponse.Period calculatePeriod(String start, String end) {
            LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
            LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
            long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;
            return new OperationAnalyseResponse.Period(start, end, String.valueOf(daysCount));
        }
    }