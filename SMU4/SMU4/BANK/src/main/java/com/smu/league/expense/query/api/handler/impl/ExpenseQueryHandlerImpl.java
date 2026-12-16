package com.smu.league.expense.query.api.handler.impl;

import com.smu.league.feign.query.response.ExpenseAnalyseResponse;
import com.smu.league.expenseDet.query.api.repository.ExpenseDetRepository;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.expense.core.model.Expense;
import com.smu.league.expense.query.api.handler.ExpenseQueryHandler;
import com.smu.league.expense.query.api.repository.ExpenseRepository;
import com.smu.league.expense.query.api.response.ExpenseResponse;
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
public class ExpenseQueryHandlerImpl implements ExpenseQueryHandler {
    private final ExpenseRepository expenseRepository;
    private final ExpenseDetRepository expenseDetRepository;

    @Override
    public Flux<ExpenseResponse> findAll() {
        return expenseRepository.findAll()
                .flatMap(expense -> Mono.just(getExpense(expense)));
    }

    @Override
    public Mono<ExpenseResponse> findByCode(GetByCodeQuery query) {
        return expenseRepository.findByExpenseCode(query.code())
                .flatMap(expense -> Mono.just(getExpense(expense)));
    }

    private ExpenseResponse getExpense(Expense expense) {
        return new ExpenseResponse(
                expense.getExpenseId(),
                expense.getExpenseCode(),
                expense.getAmount(),
                expense.getStatus(),
                expense.getUsername(),
                expense.getExpenseDate(),
                expense.getLogCreatedAt(),
                expense.getLogCreatedDate(),
                expense.getLogCreatedMonth(),
                expense.getLogCreatedYear(),
                expense.getPharmaCode(),
                expense.getPharmaName()
        );
    }

    @Override
    public Mono<ExpenseAnalyseResponse> analyse(GetByAnalysisQuery query) {
        String groupBy = "day";

        String sFilter = (query.status() != null && !query.status().isEmpty()) ? query.status() : null;
        String uFilter = (query.username() != null && !query.username().isEmpty()) ? query.username() : null;
        String pFilter = (query.pharmacyCode() != null && !query.pharmacyCode().isEmpty()) ? query.pharmacyCode() : null;

        System.out.println("=== EXPENSE ANALYSIS DEBUG ===");
        System.out.println("Status filter: " + sFilter);
        System.out.println("Username filter: " + uFilter);
        System.out.println("PharmacyCode filter: " + pFilter);
        System.out.println("Start date: " + query.start());
        System.out.println("End date: " + query.end());

        // 1. Lancement en parallèle
        Mono<ExpenseAnalyseResponse.GlobalKpi> globalKpiMono = expenseRepository.getGlobalKpi(sFilter, uFilter, pFilter, query.start(), query.end());
        Mono<List<ExpenseAnalyseResponse.StatusStat>> statusStatsMono = expenseRepository.getStatusStats(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<ExpenseAnalyseResponse.PharmaStat>> pharmaStatsMono = expenseRepository.getTopPharmas(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<ExpenseAnalyseResponse.ExpenseTypeStat>> expenseTypeStatsMono = expenseRepository.getTopExpenseTypes(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<ExpenseAnalyseResponse.ExpenseDetStat>> expenseDetStatsMono = expenseRepository.getTopExpenseDets(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<ExpenseAnalyseResponse.TimelineStat>> timelineStatsMono = expenseRepository.getTimelineStats(groupBy, sFilter, uFilter, pFilter, query.start(), query.end()).collectList();

        // 2. Max par granularité
        Mono<ExpenseAnalyseResponse.GranularityStat> maxDayMono = expenseRepository.getMaxRecordByFormat("YYYY-MM-DD", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new ExpenseAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<ExpenseAnalyseResponse.GranularityStat> maxWeekMono = expenseRepository.getMaxRecordByFormat("IYYY-IW", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new ExpenseAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<ExpenseAnalyseResponse.GranularityStat> maxMonthMono = expenseRepository.getMaxRecordByFormat("YYYY-MM", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new ExpenseAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<ExpenseAnalyseResponse.GranularityStat> maxYearMono = expenseRepository.getMaxRecordByFormat("YYYY", sFilter, uFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new ExpenseAnalyseResponse.GranularityStat("-", 0.0, "0"));

        // 3. Assemblage (10 sources)
        return Mono.zip(
                objects -> {
                    ExpenseAnalyseResponse.GlobalKpi globalKpi = (ExpenseAnalyseResponse.GlobalKpi) objects[0];
                    List<ExpenseAnalyseResponse.StatusStat> statusStats = (List<ExpenseAnalyseResponse.StatusStat>) objects[1];
                    List<ExpenseAnalyseResponse.PharmaStat> pharmaStats = (List<ExpenseAnalyseResponse.PharmaStat>) objects[2];
                    List<ExpenseAnalyseResponse.ExpenseTypeStat> expenseTypeStats = (List<ExpenseAnalyseResponse.ExpenseTypeStat>) objects[3];
                    List<ExpenseAnalyseResponse.ExpenseDetStat> expenseDetStats = (List<ExpenseAnalyseResponse.ExpenseDetStat>) objects[4];
                    List<ExpenseAnalyseResponse.TimelineStat> timelineStats = (List<ExpenseAnalyseResponse.TimelineStat>) objects[5];
                    ExpenseAnalyseResponse.GranularityStat maxDay = (ExpenseAnalyseResponse.GranularityStat) objects[6];
                    ExpenseAnalyseResponse.GranularityStat maxWeek = (ExpenseAnalyseResponse.GranularityStat) objects[7];
                    ExpenseAnalyseResponse.GranularityStat maxMonth = (ExpenseAnalyseResponse.GranularityStat) objects[8];
                    ExpenseAnalyseResponse.GranularityStat maxYear = (ExpenseAnalyseResponse.GranularityStat) objects[9];

                    List<ExpenseAnalyseResponse.StatusStat> statusStatsCalc = calculateStatusPercentages(statusStats, globalKpi.totalamount());
                    List<ExpenseAnalyseResponse.PharmaStat> pharmaStatsCalc = calculatePharmaPercentages(pharmaStats, globalKpi.totalamount());
                    List<ExpenseAnalyseResponse.ExpenseTypeStat> expenseTypeStatsCalc = calculateExpenseTypePercentages(expenseTypeStats, globalKpi.totalamount());
                    List<ExpenseAnalyseResponse.ExpenseDetStat> expenseDetStatsCalc = calculateExpenseDetPercentages(expenseDetStats, globalKpi.totalamount());

                    ExpenseAnalyseResponse.MaxRecordsByGranularity maxRecords =
                            new ExpenseAnalyseResponse.MaxRecordsByGranularity(maxDay, maxWeek, maxMonth, maxYear);
                    ExpenseAnalyseResponse.Period period = calculatePeriod(query.start(), query.end());

                    return new ExpenseAnalyseResponse(
                            globalKpi, statusStatsCalc, pharmaStatsCalc, expenseTypeStatsCalc, expenseDetStatsCalc,
                            timelineStats, maxRecords, period
                    );
                },
                globalKpiMono, statusStatsMono, pharmaStatsMono, expenseTypeStatsMono,
                expenseDetStatsMono, timelineStatsMono, maxDayMono, maxWeekMono, maxMonthMono, maxYearMono
        );
    }

    private List<ExpenseAnalyseResponse.StatusStat> calculateStatusPercentages(List<ExpenseAnalyseResponse.StatusStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new ExpenseAnalyseResponse.StatusStat(item.status(), item.count(), item.totalamount(), percentage);
        }).toList();
    }

    private List<ExpenseAnalyseResponse.PharmaStat> calculatePharmaPercentages(List<ExpenseAnalyseResponse.PharmaStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new ExpenseAnalyseResponse.PharmaStat(
                    item.pharmacode(), item.pharmaname(), item.expensecount(), item.totalamount(), percentage);
        }).toList();
    }

    private List<ExpenseAnalyseResponse.ExpenseTypeStat> calculateExpenseTypePercentages(List<ExpenseAnalyseResponse.ExpenseTypeStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new ExpenseAnalyseResponse.ExpenseTypeStat(
                    item.expensetypecode(), item.expensetypename(), item.expensecount(), item.totalamount(), percentage);
        }).toList();
    }

    private List<ExpenseAnalyseResponse.ExpenseDetStat> calculateExpenseDetPercentages(List<ExpenseAnalyseResponse.ExpenseDetStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new ExpenseAnalyseResponse.ExpenseDetStat(
                    item.expensedetname(), item.expensecount(), item.totalamount(), percentage);
        }).toList();
    }

    private ExpenseAnalyseResponse.Period calculatePeriod(String start, String end) {
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return new ExpenseAnalyseResponse.Period(start, end, String.valueOf(daysCount));
    }
}