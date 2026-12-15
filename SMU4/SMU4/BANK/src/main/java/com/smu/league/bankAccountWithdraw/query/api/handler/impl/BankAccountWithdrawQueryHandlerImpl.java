package com.smu.league.bankAccountWithdraw.query.api.handler.impl;

import com.smu.league.bankAccountWithdraw.core.model.BankAccountWithdraw;
import com.smu.league.bankAccountWithdraw.query.api.handler.BankAccountWithdrawQueryHandler;
import com.smu.league.bankAccountWithdraw.query.api.repository.BankAccountWithdrawRepository;
import com.smu.league.bankAccountWithdraw.query.api.response.BankAccountWithdrawAnalyseResponse;
import com.smu.league.bankAccountWithdraw.query.api.response.BankAccountWithdrawResponse;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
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
public class BankAccountWithdrawQueryHandlerImpl implements BankAccountWithdrawQueryHandler {
    private final BankAccountWithdrawRepository bankAccountWithdrawRepository;

    @Override
    public Flux<BankAccountWithdrawResponse> findAll() {
        return bankAccountWithdrawRepository.findAll()
                .flatMap(bankAccountWithdraw -> Mono.just(getBankAccountWithdraw(bankAccountWithdraw)));
    }

    @Override
    public Mono<BankAccountWithdrawResponse> findByCode(GetByCodeQuery query) {
        return bankAccountWithdrawRepository.findByBankAccountWithdrawCode(query.code())
                .flatMap(bankAccountWithdraw -> Mono.just(getBankAccountWithdraw(bankAccountWithdraw)));
    }


    private BankAccountWithdrawResponse getBankAccountWithdraw(BankAccountWithdraw bankAccountWithdraw) {
        return new BankAccountWithdrawResponse(
                bankAccountWithdraw.getBankAccountWithdrawId(),
                bankAccountWithdraw.getBankAccountWithdrawCode(),
                bankAccountWithdraw.getMotif(),
                bankAccountWithdraw.getAccountNo(),
                bankAccountWithdraw.getOwnerFullname(),
                bankAccountWithdraw.getAmount(),
                bankAccountWithdraw.getUsername(),
                bankAccountWithdraw.getTransactionNo(),
                bankAccountWithdraw.getIssuedAt(),
                bankAccountWithdraw.getStatus(),
                bankAccountWithdraw.getPharmacyCode(),
                bankAccountWithdraw.getPharmacyName(),
                bankAccountWithdraw.getLogCreatedAt(),
                bankAccountWithdraw.getLogCreatedDate(),
                bankAccountWithdraw.getLogCreatedMonth(),
                bankAccountWithdraw.getLogCreatedYear());
    }

    @Override
    public Mono<BankAccountWithdrawAnalyseResponse> analyse(GetByAnalysisQuery query) {
        String groupBy = "day";

        String sFilter = (query.status() != null && !query.status().isEmpty()) ? query.status() : null;
        String uFilter = (query.username() != null && !query.username().isEmpty()) ? query.username() : null;
        String pFilter = (query.pharmacyCode() != null && !query.pharmacyCode().isEmpty()) ? query.pharmacyCode() : null;

        // 1. Lancement en parallèle
        Mono<BankAccountWithdrawAnalyseResponse.GlobalKpi> globalKpiMono = bankAccountWithdrawRepository.getGlobalKpi(sFilter, uFilter, pFilter, query.start(), query.end());
        Mono<List<BankAccountWithdrawAnalyseResponse.StatusStat>> statusStatsMono = bankAccountWithdrawRepository.getStatusStats(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<BankAccountWithdrawAnalyseResponse.PharmaStat>> pharmaStatsMono = bankAccountWithdrawRepository.getTopPharmas(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<BankAccountWithdrawAnalyseResponse.OwnerStat>> ownerStatsMono = bankAccountWithdrawRepository.getTopOwners(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<BankAccountWithdrawAnalyseResponse.MotifStat>> motifStatsMono = bankAccountWithdrawRepository.getTopMotifs(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<BankAccountWithdrawAnalyseResponse.TimelineStat>> timelineStatsMono = bankAccountWithdrawRepository.getTimelineStats(groupBy, sFilter, uFilter, pFilter, query.start(), query.end()).collectList();

        // 2. Max par granularité
        Mono<BankAccountWithdrawAnalyseResponse.GranularityStat> maxDayMono = bankAccountWithdrawRepository.getMaxRecordByFormat("YYYY-MM-DD", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new BankAccountWithdrawAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<BankAccountWithdrawAnalyseResponse.GranularityStat> maxWeekMono = bankAccountWithdrawRepository.getMaxRecordByFormat("IYYY-IW", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new BankAccountWithdrawAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<BankAccountWithdrawAnalyseResponse.GranularityStat> maxMonthMono = bankAccountWithdrawRepository.getMaxRecordByFormat("YYYY-MM", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new BankAccountWithdrawAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<BankAccountWithdrawAnalyseResponse.GranularityStat> maxYearMono = bankAccountWithdrawRepository.getMaxRecordByFormat("YYYY", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new BankAccountWithdrawAnalyseResponse.GranularityStat("-", 0.0, "0"));

        // 3. Assemblage
        return Mono.zip(
                objects -> {
                    BankAccountWithdrawAnalyseResponse.GlobalKpi globalKpi = (BankAccountWithdrawAnalyseResponse.GlobalKpi) objects[0];
                    List<BankAccountWithdrawAnalyseResponse.StatusStat> statusStats = (List<BankAccountWithdrawAnalyseResponse.StatusStat>) objects[1];
                    List<BankAccountWithdrawAnalyseResponse.PharmaStat> pharmaStats = (List<BankAccountWithdrawAnalyseResponse.PharmaStat>) objects[2];
                    List<BankAccountWithdrawAnalyseResponse.OwnerStat> ownerStats = (List<BankAccountWithdrawAnalyseResponse.OwnerStat>) objects[3];
                    List<BankAccountWithdrawAnalyseResponse.MotifStat> motifStats = (List<BankAccountWithdrawAnalyseResponse.MotifStat>) objects[4];
                    List<BankAccountWithdrawAnalyseResponse.TimelineStat> timelineStats = (List<BankAccountWithdrawAnalyseResponse.TimelineStat>) objects[5];
                    BankAccountWithdrawAnalyseResponse.GranularityStat maxDay = (BankAccountWithdrawAnalyseResponse.GranularityStat) objects[6];
                    BankAccountWithdrawAnalyseResponse.GranularityStat maxWeek = (BankAccountWithdrawAnalyseResponse.GranularityStat) objects[7];
                    BankAccountWithdrawAnalyseResponse.GranularityStat maxMonth = (BankAccountWithdrawAnalyseResponse.GranularityStat) objects[8];
                    BankAccountWithdrawAnalyseResponse.GranularityStat maxYear = (BankAccountWithdrawAnalyseResponse.GranularityStat) objects[9];

                    List<BankAccountWithdrawAnalyseResponse.StatusStat> statusStatsCalc = calculateStatusPercentages(statusStats, globalKpi.totalamount());
                    List<BankAccountWithdrawAnalyseResponse.PharmaStat> pharmaStatsCalc = calculatePharmaPercentages(pharmaStats, globalKpi.totalamount());
                    List<BankAccountWithdrawAnalyseResponse.OwnerStat> ownerStatsCalc = calculateOwnerPercentages(ownerStats, globalKpi.totalamount());
                    List<BankAccountWithdrawAnalyseResponse.MotifStat> motifStatsCalc = calculateMotifPercentages(motifStats, globalKpi.totalamount());

                    BankAccountWithdrawAnalyseResponse.MaxRecordsByGranularity maxRecords =
                            new BankAccountWithdrawAnalyseResponse.MaxRecordsByGranularity(maxDay, maxWeek, maxMonth, maxYear);
                    BankAccountWithdrawAnalyseResponse.Period period = calculatePeriod(query.start(), query.end());

                    return new BankAccountWithdrawAnalyseResponse(
                            globalKpi, statusStatsCalc, pharmaStatsCalc, ownerStatsCalc, motifStatsCalc,
                            timelineStats, maxRecords, period
                    );
                },
                globalKpiMono, statusStatsMono, pharmaStatsMono, ownerStatsMono,
                motifStatsMono, timelineStatsMono, maxDayMono, maxWeekMono, maxMonthMono, maxYearMono
        );
    }

    private List<BankAccountWithdrawAnalyseResponse.StatusStat> calculateStatusPercentages(List<BankAccountWithdrawAnalyseResponse.StatusStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new BankAccountWithdrawAnalyseResponse.StatusStat(item.status(), item.count(), item.totalamount(), percentage);
        }).toList();
    }

    private List<BankAccountWithdrawAnalyseResponse.PharmaStat> calculatePharmaPercentages(List<BankAccountWithdrawAnalyseResponse.PharmaStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new BankAccountWithdrawAnalyseResponse.PharmaStat(
                    item.pharmacycode(), item.pharmacyname(), item.withdrawcount(), item.totalamount(), percentage);
        }).toList();
    }

    private List<BankAccountWithdrawAnalyseResponse.OwnerStat> calculateOwnerPercentages(List<BankAccountWithdrawAnalyseResponse.OwnerStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new BankAccountWithdrawAnalyseResponse.OwnerStat(
                    item.accountno(), item.ownerfullname(), item.withdrawcount(), item.totalamount(), percentage);
        }).toList();
    }

    private List<BankAccountWithdrawAnalyseResponse.MotifStat> calculateMotifPercentages(List<BankAccountWithdrawAnalyseResponse.MotifStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new BankAccountWithdrawAnalyseResponse.MotifStat(
                    item.motif(), item.withdrawcount(), item.totalamount(), percentage);
        }).toList();
    }

    private BankAccountWithdrawAnalyseResponse.Period calculatePeriod(String start, String end) {
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return new BankAccountWithdrawAnalyseResponse.Period(start, end, String.valueOf(daysCount));
    }
}