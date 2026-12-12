package com.smu.league.closure.query.api.handler.impl;

import com.smu.league.closure.query.api.response.ClosureAnalyseResponse;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.closure.core.model.Closure;
import com.smu.league.closure.query.api.handler.ClosureQueryHandler;
import com.smu.league.closure.query.api.repository.ClosureRepository;
import com.smu.league.closure.query.api.response.ClosureResponse;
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
public class ClosureQueryHandlerImpl implements ClosureQueryHandler {
    private final ClosureRepository closureRepository;

    @Override
    public Flux<ClosureResponse> findAll() {
        return closureRepository.findAll()
                .flatMap(closure -> Mono.just(getClosure(closure)));
    }

    @Override
    public Mono<ClosureResponse> findByCode(GetByCodeQuery query) {
        return closureRepository.findByClosureCode(query.code())
                .flatMap(closure -> Mono.just(getClosure(closure)));
    }


    private ClosureResponse getClosure(Closure closure) {
        return new ClosureResponse(closure.getClosureId(),
                closure.getClosureCode(),
                closure.getUsername(),
                closure.getAmount(),
                closure.getPhysicalAmount(),
                closure.getPerte(),
                closure.getExcess(),
                closure.getIssuedAt(),
                closure.getPharmacyCode(),
                closure.getPharmacyName(),
                closure.getStatus(),
                closure.getLogCreatedAt(),
                closure.getLogCreatedDate(),
                closure.getLogCreatedMonth(),
                closure.getLogCreatedYear());
    }

    @Override
    public Mono<ClosureAnalyseResponse> analyse(GetByAnalysisQuery query) {
        String groupBy = "day";

        String sFilter = (query.status() != null && !query.status().isEmpty()) ? query.status() : null;
        String uFilter = (query.username() != null && !query.username().isEmpty()) ? query.username() : null;
        String pFilter = (query.pharmacyCode() != null && !query.pharmacyCode().isEmpty()) ? query.pharmacyCode() : null;

        // 1. Lancement en parallèle
        Mono<ClosureAnalyseResponse.GlobalKpi> globalKpiMono = closureRepository.getGlobalKpi(sFilter, uFilter, pFilter, query.start(), query.end());
        Mono<List<ClosureAnalyseResponse.StatusStat>> statusStatsMono = closureRepository.getStatusStats(sFilter, uFilter, pFilter,  query.start(),query.end()).collectList();
        Mono<List<ClosureAnalyseResponse.PharmaStat>> pharmaStatsMono = closureRepository.getTopPharmas(sFilter, uFilter, pFilter,  query.start(),query.end()).collectList();
        Mono<List<ClosureAnalyseResponse.TimelineStat>> timelineStatsMono = closureRepository.getTimelineStats(groupBy, sFilter, uFilter, pFilter,  query.start(),query.end()).collectList();

        // 2. Max par granularité
        Mono<ClosureAnalyseResponse.GranularityStat> maxDayMono = closureRepository.getMaxRecordByFormat("YYYY-MM-DD", sFilter, uFilter, pFilter,  query.start(),query.end())
                .defaultIfEmpty(new ClosureAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<ClosureAnalyseResponse.GranularityStat> maxWeekMono = closureRepository.getMaxRecordByFormat("IYYY-IW", sFilter, uFilter, pFilter,  query.start(),query.end())
                .defaultIfEmpty(new ClosureAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<ClosureAnalyseResponse.GranularityStat> maxMonthMono = closureRepository.getMaxRecordByFormat("YYYY-MM", sFilter, uFilter, pFilter,  query.start(),query.end())
                .defaultIfEmpty(new ClosureAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<ClosureAnalyseResponse.GranularityStat> maxYearMono = closureRepository.getMaxRecordByFormat("YYYY", sFilter, uFilter, pFilter,  query.start(),query.end())
                .defaultIfEmpty(new ClosureAnalyseResponse.GranularityStat("-", 0.0, "0"));

        // 3. Assemblage (7 sources au total)
        return Mono.zip(
                objects -> {
                    ClosureAnalyseResponse.GlobalKpi globalKpi = (ClosureAnalyseResponse.GlobalKpi) objects[0];
                    List<ClosureAnalyseResponse.StatusStat> statusStats = (List<ClosureAnalyseResponse.StatusStat>) objects[1];
                    List<ClosureAnalyseResponse.PharmaStat> pharmaStats = (List<ClosureAnalyseResponse.PharmaStat>) objects[2];
                    List<ClosureAnalyseResponse.TimelineStat> timelineStats = (List<ClosureAnalyseResponse.TimelineStat>) objects[3];
                    ClosureAnalyseResponse.GranularityStat maxDay = (ClosureAnalyseResponse.GranularityStat) objects[4];
                    ClosureAnalyseResponse.GranularityStat maxWeek = (ClosureAnalyseResponse.GranularityStat) objects[5];
                    ClosureAnalyseResponse.GranularityStat maxMonth = (ClosureAnalyseResponse.GranularityStat) objects[6];
                    ClosureAnalyseResponse.GranularityStat maxYear = (ClosureAnalyseResponse.GranularityStat) objects[7];

                    List<ClosureAnalyseResponse.StatusStat> statusStatsCalc = calculateStatusPercentages(statusStats, globalKpi.totalamount());
                    List<ClosureAnalyseResponse.PharmaStat> pharmaStatsCalc = calculatePharmaPercentages(pharmaStats, globalKpi.totalamount());

                    ClosureAnalyseResponse.MaxRecordsByGranularity maxRecords =
                            new ClosureAnalyseResponse.MaxRecordsByGranularity(maxDay, maxWeek, maxMonth, maxYear);
                    ClosureAnalyseResponse.Period period = calculatePeriod(query.start(), query.end());

                    return new ClosureAnalyseResponse(
                            globalKpi, statusStatsCalc, pharmaStatsCalc, timelineStats, maxRecords, period
                    );
                },
                globalKpiMono, statusStatsMono, pharmaStatsMono, timelineStatsMono,
                maxDayMono, maxWeekMono, maxMonthMono, maxYearMono
        );
    }

    private List<ClosureAnalyseResponse.StatusStat> calculateStatusPercentages(List<ClosureAnalyseResponse.StatusStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new ClosureAnalyseResponse.StatusStat(item.status(), item.count(), item.totalamount(), percentage);
        }).toList();
    }

    private List<ClosureAnalyseResponse.PharmaStat> calculatePharmaPercentages(List<ClosureAnalyseResponse.PharmaStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new ClosureAnalyseResponse.PharmaStat(
                    item.pharmacycode(), item.pharmacyname(), item.closurecount(), item.totalamount(), percentage);
        }).toList();
    }

    private ClosureAnalyseResponse.Period calculatePeriod(String start, String end) {
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return new ClosureAnalyseResponse.Period(start, end, String.valueOf(daysCount));
    }
}
    
