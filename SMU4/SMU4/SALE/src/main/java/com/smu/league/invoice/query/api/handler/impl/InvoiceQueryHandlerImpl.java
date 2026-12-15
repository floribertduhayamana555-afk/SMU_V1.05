package com.smu.league.invoice.query.api.handler.impl;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.invoice.core.model.Invoice;
import com.smu.league.invoice.query.api.handler.InvoiceQueryHandler;
import com.smu.league.invoice.query.api.repository.InvoiceRepository;
import com.smu.league.invoice.query.api.response.InvoiceAnalyseResponse;
import com.smu.league.invoice.query.api.response.InvoiceResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceQueryHandlerImpl implements InvoiceQueryHandler {

    private final InvoiceRepository repository;

    @Override
    public Flux<InvoiceResponse> getAll() {
        return repository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<InvoiceResponse> getByCode(GetByCodeQuery query) {
        return repository.findByInvoiceCode(query.code()).map(this::toResponse);
    }

    @Override
    public Mono<InvoiceAnalyseResponse> analyse(GetByAnalysisQuery query) {
        String groupBy = "day";

        String sFilter = (query.status() != null && !query.status().isEmpty()) ? query.status() : null;
        String uFilter = (query.username() != null && !query.username().isEmpty()) ? query.username() : null;
        String pFilter = (query.pharmacyCode() != null && !query.pharmacyCode().isEmpty()) ? query.pharmacyCode() : null;

        // 1. Lancement de toutes les requêtes d'agrégation en parallèle
        Mono<InvoiceAnalyseResponse.GlobalKpi> globalKpiMono = repository.getGlobalKpi(sFilter, uFilter, pFilter, query.start(), query.end());

        Mono<List<InvoiceAnalyseResponse.StatusStat>> statusStatsMono = repository.getStatusStats(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<InvoiceAnalyseResponse.PharmaStat>> pharmaStatsMono = repository.getTopPharmas(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<InvoiceAnalyseResponse.DrugStat>> drugStatsMono = repository.getTopDrugs(sFilter, uFilter, pFilter, query.start(), query.end()).collectList();

        Mono<List<InvoiceAnalyseResponse.TimelineStat>> timelineStatsMono = repository.getTimelineStats(groupBy, sFilter, uFilter, pFilter, query.start(), query.end()).collectList();

        // 2. Calcul des Max par granularité (4 petites requêtes très rapides)
        Mono<InvoiceAnalyseResponse.GranularityStat> maxDayMono = repository.getMaxRecordByFormat("YYYY-MM-DD", sFilter, uFilter, pFilter, query.start(), query.end()).defaultIfEmpty(new InvoiceAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<InvoiceAnalyseResponse.GranularityStat> maxWeekMono = repository.getMaxRecordByFormat("IYYY-IW", sFilter, uFilter, pFilter, query.start(), query.end()).defaultIfEmpty(new InvoiceAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<InvoiceAnalyseResponse.GranularityStat> maxMonthMono = repository.getMaxRecordByFormat("YYYY-MM", sFilter, uFilter, pFilter, query.start(), query.end()).defaultIfEmpty(new InvoiceAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<InvoiceAnalyseResponse.GranularityStat> maxYearMono = repository.getMaxRecordByFormat("YYYY", sFilter, uFilter, pFilter, query.start(), query.end()).defaultIfEmpty(new InvoiceAnalyseResponse.GranularityStat("-", 0.0, "0"));

        // 3. Assemblage réactif
        return Mono.zip(
                objects -> {
                    InvoiceAnalyseResponse.GlobalKpi globalKpi = (InvoiceAnalyseResponse.GlobalKpi) objects[0];
                    List<InvoiceAnalyseResponse.StatusStat> statusStats = (List<InvoiceAnalyseResponse.StatusStat>) objects[1];
                    List<InvoiceAnalyseResponse.PharmaStat> pharmaStats = (List<InvoiceAnalyseResponse.PharmaStat>) objects[2];
                    List<InvoiceAnalyseResponse.DrugStat> drugStats = (List<InvoiceAnalyseResponse.DrugStat>) objects[3];
                    List<InvoiceAnalyseResponse.TimelineStat> timelineStats = (List<InvoiceAnalyseResponse.TimelineStat>) objects[4];
                    InvoiceAnalyseResponse.GranularityStat maxDay = (InvoiceAnalyseResponse.GranularityStat) objects[5];
                    InvoiceAnalyseResponse.GranularityStat maxWeek = (InvoiceAnalyseResponse.GranularityStat) objects[6];
                    InvoiceAnalyseResponse.GranularityStat maxMonth = (InvoiceAnalyseResponse.GranularityStat) objects[7];
                    InvoiceAnalyseResponse.GranularityStat maxYear = (InvoiceAnalyseResponse.GranularityStat) objects[8];

                    // Calcul des pourcentages côté Java (léger, car les listes sont déjà agrégées et petites : max 10 éléments)
                    List<InvoiceAnalyseResponse.StatusStat> statusStatsCalculated = calculateStatusPercentages(statusStats, globalKpi.totalamount());
                    List<InvoiceAnalyseResponse.PharmaStat> pharmaStatsCalculated = calculatePharmaPercentages(pharmaStats, globalKpi.totalamount());
                    List<InvoiceAnalyseResponse.DrugStat> drugStatsCalculated = calculateDrugPercentages(drugStats, globalKpi.totalamount());

                    InvoiceAnalyseResponse.MaxRecordsByGranularity maxRecords = new InvoiceAnalyseResponse.MaxRecordsByGranularity(
                            maxDay, maxWeek, maxMonth, maxYear
                    );

                    InvoiceAnalyseResponse.Period period = calculatePeriod(query.start(), query.end());

                    return new InvoiceAnalyseResponse(
                            globalKpi, statusStatsCalculated, pharmaStatsCalculated, drugStatsCalculated,
                            timelineStats, maxRecords, period
                    );
                },
                globalKpiMono, statusStatsMono, pharmaStatsMono, drugStatsMono,
                timelineStatsMono, maxDayMono, maxWeekMono, maxMonthMono, maxYearMono
        );
    }

    private List<InvoiceAnalyseResponse.StatusStat> calculateStatusPercentages(List<InvoiceAnalyseResponse.StatusStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemAmount = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemAmount / total) * 100;
            return new InvoiceAnalyseResponse.StatusStat(item.status(), item.count(), item.totalamount(), item.totalquantity(), percentage);
        }).toList();
    }

    private List<InvoiceAnalyseResponse.PharmaStat> calculatePharmaPercentages(List<InvoiceAnalyseResponse.PharmaStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemAmount = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemAmount / total) * 100;
            return new InvoiceAnalyseResponse.PharmaStat(item.pharmacode(), item.pharmaname(), item.invoicecount(), item.totalamount(), item.totalquantity(), percentage);
        }).toList();
    }

    private List<InvoiceAnalyseResponse.DrugStat> calculateDrugPercentages(List<InvoiceAnalyseResponse.DrugStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemAmount = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemAmount / total) * 100;
            return new InvoiceAnalyseResponse.DrugStat(item.drugcode(), item.drugname(), item.totalquantity(), item.totalamount(), item.invoicecount(), percentage);
        }).toList();
    }

    private InvoiceAnalyseResponse.Period calculatePeriod(String start, String end) {
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return new InvoiceAnalyseResponse.Period(start, end, String.valueOf(daysCount));
    }

    private InvoiceResponse toResponse(Invoice e) {
        return new InvoiceResponse(
                e.getInvoiceId(),
                e.getInvoiceCode(),
                e.getPharmaCode(),
                e.getPharmaName(),
                e.getAmount(),
                e.getQty(),
                e.getUsername(),
                e.getCustomerFullname(),
                e.getCustomerPhone(),
                e.getStatus(),
                e.getRecordDate(),
                e.getLogCreatedAt(),
                e.getLogCreatedDate(),
                e.getLogCreatedMonth(),
                e.getLogCreatedYear()
        );
    }
}
