package com.smu.league.crash.query.api.handler.impl;

import com.smu.league.crash.query.api.response.CrashAnalyseResponse;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.query.query.CrashSumQuery;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.crash.core.model.Crash;
import com.smu.league.crash.query.api.response.CrashSumByStatusResponse;
import com.smu.league.crash.query.api.handler.CrashQueryHandler;
import com.smu.league.crash.query.api.repository.CrashRepository;
import com.smu.league.crash.query.api.response.CrashResponse;
import com.smu.league.feign.query.query.GetByDateAndUserAndPharmacyAndStatusQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Component
@AllArgsConstructor
public class CrashQueryHandlerImpl implements CrashQueryHandler {
    private final CrashRepository crashRepository;

    @Override
    public Flux<CrashResponse> findAll() {
        return crashRepository.findAll()
                .flatMap(crash -> Mono.just(getCrash(crash)));
    }

    @Override
    public Flux<CrashResponse> findByClose(GetByDateAndUserAndPharmacyAndStatusQuery query) {
        return crashRepository.findAllByLogCreatedDateAndUsernameAndPharmacyCodeAndStatus(query.dates(), query.username(), query.pharmacy(), STATUS.INVALID.getCode())
                .flatMap(crash -> Mono.just(getCrash(crash)));
    }

    @Override
    public Mono<CrashResponse> findByCode(GetByCodeQuery query) {
        return crashRepository.findByCrashCode(query.code())
                .flatMap(crash -> Mono.just(getCrash(crash)));
    }

    @Override
    public Mono<CrashSumByStatusResponse> getSumByStatus(CrashSumQuery filter) {
        return crashRepository.findByPharmacyCodeAndStatus(filter.pharmacyCode(), filter.status())
                .collectList()
                .map(crashes -> {
                    double totalAmount = crashes.stream().mapToDouble(Crash::getAmount).sum();
                    String pharmacyName = crashes.isEmpty() ? null : crashes.get(0).getPharmacyName();

                    Map<Double, CrashSumByStatusResponse.RetraitCombination> resultatsMap = new HashMap<>();
                    genererCombinaisons(crashes, new ArrayList<>(), 0, 0, 3, resultatsMap);

                    List<CrashSumByStatusResponse.RetraitCombination> possibleWithdrawals = resultatsMap.values().stream().toList();

                    return new CrashSumByStatusResponse(totalAmount, filter.pharmacyCode(), pharmacyName, filter.status(), possibleWithdrawals);
                });
    }

    private void genererCombinaisons(List<Crash> crashes, List<String> actuels, int index, double sommeActuelle, int maxLignes, Map<Double, CrashSumByStatusResponse.RetraitCombination> resultatsMap) {
        if (actuels.size() > maxLignes) return;

        if (!actuels.isEmpty()) {
            resultatsMap.putIfAbsent(sommeActuelle, new CrashSumByStatusResponse.RetraitCombination(sommeActuelle));
        }

        if (index >= crashes.size()) return;

        Crash crash = crashes.get(index);
        actuels.add(crash.getCrashCode() + " (" + crash.getAmount() + ")");
        genererCombinaisons(crashes, actuels, index + 1, sommeActuelle + crash.getAmount(), maxLignes, resultatsMap);

        actuels.remove(actuels.size() - 1);
        genererCombinaisons(crashes, actuels, index + 1, sommeActuelle, maxLignes, resultatsMap);
    }

    private CrashResponse getCrash(Crash crash) {
        return new CrashResponse(
                crash.getCrashId(),
                crash.getCrashCode(),
                crash.getAmount(),
                crash.getUsername(),
                crash.getPharmacyCode(),
                crash.getPharmacyName(),
                crash.getMotif(),
                crash.getStatus(),
                crash.getLogCreatedAt(),
                crash.getLogCreatedDate(),
                crash.getLogCreatedMonth(),
                crash.getLogCreatedYear()
        );
    }

    @Override
    public Mono<CrashAnalyseResponse> analyse(GetByAnalysisQuery query) {
        String groupBy = "day";

        String sFilter = (query.status() != null && !query.status().isEmpty()) ? query.status() : null;
        String uFilter = (query.username() != null && !query.username().isEmpty()) ? query.username() : null;
        String pFilter = (query.pharmacyCode() != null && !query.pharmacyCode().isEmpty()) ? query.pharmacyCode() : null;

        // 1. Lancement en parallèle
        Mono<CrashAnalyseResponse.GlobalKpi> globalKpiMono = crashRepository.getGlobalKpi(sFilter, uFilter, pFilter, query.start(), query.end());
        Mono<List<CrashAnalyseResponse.StatusStat>> statusStatsMono = crashRepository.getStatusStats(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<CrashAnalyseResponse.PharmaStat>> pharmaStatsMono = crashRepository.getTopPharmas(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<CrashAnalyseResponse.MotifStat>> motifStatsMono = crashRepository.getTopMotifs(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<CrashAnalyseResponse.TimelineStat>> timelineStatsMono = crashRepository.getTimelineStats(groupBy, sFilter, uFilter, pFilter, query.start(), query.end()).collectList();

        // 2. Max par granularité
        Mono<CrashAnalyseResponse.GranularityStat> maxDayMono = crashRepository.getMaxRecordByFormat("YYYY-MM-DD", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new CrashAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<CrashAnalyseResponse.GranularityStat> maxWeekMono = crashRepository.getMaxRecordByFormat("IYYY-IW", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new CrashAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<CrashAnalyseResponse.GranularityStat> maxMonthMono = crashRepository.getMaxRecordByFormat("YYYY-MM", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new CrashAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<CrashAnalyseResponse.GranularityStat> maxYearMono = crashRepository.getMaxRecordByFormat("YYYY", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new CrashAnalyseResponse.GranularityStat("-", 0.0, "0"));

        // 3. Assemblage (9 sources)
        return Mono.zip(
                objects -> {
                    CrashAnalyseResponse.GlobalKpi globalKpi = (CrashAnalyseResponse.GlobalKpi) objects[0];
                    List<CrashAnalyseResponse.StatusStat> statusStats = (List<CrashAnalyseResponse.StatusStat>) objects[1];
                    List<CrashAnalyseResponse.PharmaStat> pharmaStats = (List<CrashAnalyseResponse.PharmaStat>) objects[2];
                    List<CrashAnalyseResponse.MotifStat> motifStats = (List<CrashAnalyseResponse.MotifStat>) objects[3];
                    List<CrashAnalyseResponse.TimelineStat> timelineStats = (List<CrashAnalyseResponse.TimelineStat>) objects[4];
                    CrashAnalyseResponse.GranularityStat maxDay = (CrashAnalyseResponse.GranularityStat) objects[5];
                    CrashAnalyseResponse.GranularityStat maxWeek = (CrashAnalyseResponse.GranularityStat) objects[6];
                    CrashAnalyseResponse.GranularityStat maxMonth = (CrashAnalyseResponse.GranularityStat) objects[7];
                    CrashAnalyseResponse.GranularityStat maxYear = (CrashAnalyseResponse.GranularityStat) objects[8];

                    List<CrashAnalyseResponse.StatusStat> statusStatsCalc = calculateStatusPercentages(statusStats, globalKpi.totalamount());
                    List<CrashAnalyseResponse.PharmaStat> pharmaStatsCalc = calculatePharmaPercentages(pharmaStats, globalKpi.totalamount());
                    List<CrashAnalyseResponse.MotifStat> motifStatsCalc = calculateMotifPercentages(motifStats, globalKpi.totalamount());

                    CrashAnalyseResponse.MaxRecordsByGranularity maxRecords =
                            new CrashAnalyseResponse.MaxRecordsByGranularity(maxDay, maxWeek, maxMonth, maxYear);
                    CrashAnalyseResponse.Period period = calculatePeriod(query.start(), query.end());

                    return new CrashAnalyseResponse(
                            globalKpi, statusStatsCalc, pharmaStatsCalc, motifStatsCalc,
                            timelineStats, maxRecords, period
                    );
                },
                globalKpiMono, statusStatsMono, pharmaStatsMono, motifStatsMono,
                timelineStatsMono, maxDayMono, maxWeekMono, maxMonthMono, maxYearMono
        );
    }

    private List<CrashAnalyseResponse.StatusStat> calculateStatusPercentages(List<CrashAnalyseResponse.StatusStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new CrashAnalyseResponse.StatusStat(item.status(), item.count(), item.totalamount(), percentage);
        }).toList();
    }

    private List<CrashAnalyseResponse.PharmaStat> calculatePharmaPercentages(List<CrashAnalyseResponse.PharmaStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new CrashAnalyseResponse.PharmaStat(
                    item.pharmacycode(), item.pharmacyname(), item.crashcount(), item.totalamount(), percentage);
        }).toList();
    }

    private List<CrashAnalyseResponse.MotifStat> calculateMotifPercentages(List<CrashAnalyseResponse.MotifStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new CrashAnalyseResponse.MotifStat(
                    item.motif(), item.crashcount(), item.totalamount(), percentage);
        }).toList();
    }

    private CrashAnalyseResponse.Period calculatePeriod(String start, String end) {
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return new CrashAnalyseResponse.Period(start, end, String.valueOf(daysCount));
    }
}
