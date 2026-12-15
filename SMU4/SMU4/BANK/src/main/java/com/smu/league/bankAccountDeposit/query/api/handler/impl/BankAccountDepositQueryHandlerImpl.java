package com.smu.league.bankAccountDeposit.query.api.handler.impl;

import com.smu.league.bankAccountDeposit.core.model.BankAccountDeposit;
import com.smu.league.bankAccountDeposit.query.api.handler.BankAccountDepositQueryHandler;
import com.smu.league.bankAccountDeposit.query.api.repository.BankAccountDepositRepository;
import com.smu.league.bankAccountDeposit.query.api.response.BankAccountDepositAnalyseResponse;
import com.smu.league.bankAccountDeposit.query.api.response.BankAccountDepositResponse;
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
public class BankAccountDepositQueryHandlerImpl implements BankAccountDepositQueryHandler {
    private final BankAccountDepositRepository bankAccountDepositRepository;

    @Override
    public Flux<BankAccountDepositResponse> findAll() {
        return bankAccountDepositRepository.findAll()
                .flatMap(bankAccountDeposit -> Mono.just(getBankAccountDeposit(bankAccountDeposit)));
    }

    @Override
    public Mono<BankAccountDepositResponse> findByCode(GetByCodeQuery query) {
        return bankAccountDepositRepository.findByBankAccountDepositCode(query.code())
                .flatMap(bankAccountDeposit -> Mono.just(getBankAccountDeposit(bankAccountDeposit)));
    }

    private BankAccountDepositResponse getBankAccountDeposit(BankAccountDeposit bankAccountDeposit) {
        return new BankAccountDepositResponse(
                bankAccountDeposit.getBankAccountDepositId(),
                bankAccountDeposit.getBankAccountDepositCode(),
                bankAccountDeposit.getMotif(),
                bankAccountDeposit.getAccountNo(),
                bankAccountDeposit.getOwnerFullname(),
                bankAccountDeposit.getAmount(),
                bankAccountDeposit.getUsername(),
                bankAccountDeposit.getTransactionNo(),
                bankAccountDeposit.getIssuedAt(),
                bankAccountDeposit.getStatus(),
                bankAccountDeposit.getPharmacyCode(),
                bankAccountDeposit.getPharmacyName(),
                bankAccountDeposit.getLogCreatedAt(),
                bankAccountDeposit.getLogCreatedDate(),
                bankAccountDeposit.getLogCreatedMonth(),
                bankAccountDeposit.getLogCreatedYear());
    }
    @Override
    public Mono<BankAccountDepositAnalyseResponse> analyse(GetByAnalysisQuery query) {
        String groupBy = "day";

        String sFilter = (query.status() != null && !query.status().isEmpty()) ? query.status() : null;
        String uFilter = (query.username() != null && !query.username().isEmpty()) ? query.username() : null;
        String pFilter = (query.pharmacyCode() != null && !query.pharmacyCode().isEmpty()) ? query.pharmacyCode() : null;

        // 1. Lancement en parallèle
        Mono<BankAccountDepositAnalyseResponse.GlobalKpi> globalKpiMono = bankAccountDepositRepository.getGlobalKpi(sFilter, uFilter, pFilter, query.start(), query.end());
        Mono<List<BankAccountDepositAnalyseResponse.StatusStat>> statusStatsMono = bankAccountDepositRepository.getStatusStats(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<BankAccountDepositAnalyseResponse.PharmaStat>> pharmaStatsMono = bankAccountDepositRepository.getTopPharmas(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<BankAccountDepositAnalyseResponse.OwnerStat>> ownerStatsMono = bankAccountDepositRepository.getTopOwners(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<BankAccountDepositAnalyseResponse.MotifStat>> motifStatsMono = bankAccountDepositRepository.getTopMotifs(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<BankAccountDepositAnalyseResponse.TimelineStat>> timelineStatsMono = bankAccountDepositRepository.getTimelineStats(groupBy, sFilter, uFilter, pFilter, query.start(), query.end()).collectList();

        // 2. Max par granularité
        Mono<BankAccountDepositAnalyseResponse.GranularityStat> maxDayMono = bankAccountDepositRepository.getMaxRecordByFormat("YYYY-MM-DD", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new BankAccountDepositAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<BankAccountDepositAnalyseResponse.GranularityStat> maxWeekMono = bankAccountDepositRepository.getMaxRecordByFormat("IYYY-IW", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new BankAccountDepositAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<BankAccountDepositAnalyseResponse.GranularityStat> maxMonthMono = bankAccountDepositRepository.getMaxRecordByFormat("YYYY-MM", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new BankAccountDepositAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<BankAccountDepositAnalyseResponse.GranularityStat> maxYearMono = bankAccountDepositRepository.getMaxRecordByFormat("YYYY", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new BankAccountDepositAnalyseResponse.GranularityStat("-", 0.0, "0"));

        // 3. Assemblage
        return Mono.zip(
                objects -> {
                    BankAccountDepositAnalyseResponse.GlobalKpi globalKpi = (BankAccountDepositAnalyseResponse.GlobalKpi) objects[0];
                    List<BankAccountDepositAnalyseResponse.StatusStat> statusStats = (List<BankAccountDepositAnalyseResponse.StatusStat>) objects[1];
                    List<BankAccountDepositAnalyseResponse.PharmaStat> pharmaStats = (List<BankAccountDepositAnalyseResponse.PharmaStat>) objects[2];
                    List<BankAccountDepositAnalyseResponse.OwnerStat> ownerStats = (List<BankAccountDepositAnalyseResponse.OwnerStat>) objects[3];
                    List<BankAccountDepositAnalyseResponse.MotifStat> motifStats = (List<BankAccountDepositAnalyseResponse.MotifStat>) objects[4];
                    List<BankAccountDepositAnalyseResponse.TimelineStat> timelineStats = (List<BankAccountDepositAnalyseResponse.TimelineStat>) objects[5];
                    BankAccountDepositAnalyseResponse.GranularityStat maxDay = (BankAccountDepositAnalyseResponse.GranularityStat) objects[6];
                    BankAccountDepositAnalyseResponse.GranularityStat maxWeek = (BankAccountDepositAnalyseResponse.GranularityStat) objects[7];
                    BankAccountDepositAnalyseResponse.GranularityStat maxMonth = (BankAccountDepositAnalyseResponse.GranularityStat) objects[8];
                    BankAccountDepositAnalyseResponse.GranularityStat maxYear = (BankAccountDepositAnalyseResponse.GranularityStat) objects[9];

                    List<BankAccountDepositAnalyseResponse.StatusStat> statusStatsCalc = calculateStatusPercentages(statusStats, globalKpi.totalamount());
                    List<BankAccountDepositAnalyseResponse.PharmaStat> pharmaStatsCalc = calculatePharmaPercentages(pharmaStats, globalKpi.totalamount());
                    List<BankAccountDepositAnalyseResponse.OwnerStat> ownerStatsCalc = calculateOwnerPercentages(ownerStats, globalKpi.totalamount());
                    List<BankAccountDepositAnalyseResponse.MotifStat> motifStatsCalc = calculateMotifPercentages(motifStats, globalKpi.totalamount());

                    BankAccountDepositAnalyseResponse.MaxRecordsByGranularity maxRecords =
                            new BankAccountDepositAnalyseResponse.MaxRecordsByGranularity(maxDay, maxWeek, maxMonth, maxYear);
                    BankAccountDepositAnalyseResponse.Period period = calculatePeriod(query.start(), query.end());

                    return new BankAccountDepositAnalyseResponse(
                            globalKpi, statusStatsCalc, pharmaStatsCalc, ownerStatsCalc, motifStatsCalc,
                            timelineStats, maxRecords, period
                    );
                },
                globalKpiMono, statusStatsMono, pharmaStatsMono, ownerStatsMono,
                motifStatsMono, timelineStatsMono, maxDayMono, maxWeekMono, maxMonthMono, maxYearMono
        );
    }

    private List<BankAccountDepositAnalyseResponse.StatusStat> calculateStatusPercentages(List<BankAccountDepositAnalyseResponse.StatusStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new BankAccountDepositAnalyseResponse.StatusStat(item.status(), item.count(), item.totalamount(), percentage);
        }).toList();
    }

    private List<BankAccountDepositAnalyseResponse.PharmaStat> calculatePharmaPercentages(List<BankAccountDepositAnalyseResponse.PharmaStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new BankAccountDepositAnalyseResponse.PharmaStat(item.pharmacycode(), item.pharmacyname(), item.depositcount(), item.totalamount(), percentage);
        }).toList();
    }

    private List<BankAccountDepositAnalyseResponse.OwnerStat> calculateOwnerPercentages(List<BankAccountDepositAnalyseResponse.OwnerStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new BankAccountDepositAnalyseResponse.OwnerStat(item.accountno(), item.ownerfullname(), item.depositcount(), item.totalamount(), percentage);
        }).toList();
    }

    private List<BankAccountDepositAnalyseResponse.MotifStat> calculateMotifPercentages(List<BankAccountDepositAnalyseResponse.MotifStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new BankAccountDepositAnalyseResponse.MotifStat(item.motif(), item.depositcount(), item.totalamount(), percentage);
        }).toList();
    }

    private BankAccountDepositAnalyseResponse.Period calculatePeriod(String start, String end) {
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return new BankAccountDepositAnalyseResponse.Period(start, end, String.valueOf(daysCount));
    }


}



