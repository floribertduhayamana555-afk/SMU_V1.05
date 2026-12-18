package com.smu.league.purchase.purchaseinvoice.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.purchase.purchaseinvoice.core.model.Purchase;
import com.smu.league.purchase.purchaseinvoice.query.api.handler.PurchaseQueryHandler;
import com.smu.league.purchase.purchaseinvoice.query.api.repository.PurchaseRepository;
import com.smu.league.purchase.purchaseinvoice.query.api.response.PurchaseAnalyseResponse;
import com.smu.league.purchase.purchaseinvoice.query.api.response.PurchaseResponse;
import com.smu.league.purchase.purchaseinvoicedet.core.model.PurchaseDet;
import com.smu.league.purchase.purchaseinvoicedet.query.api.repository.PurchaseDetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseQueryHandlerImpl implements PurchaseQueryHandler {

    private final PurchaseRepository purchaseRepository;
    private final PurchaseDetRepository purchaseDetRepository;

    @Override
    public Flux<PurchaseResponse> getAll() {
        return purchaseRepository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<PurchaseResponse> getByCode(GetByCodeQuery query) {
        return purchaseRepository.findByPurchaseCode(query.code()).map(this::toResponse);
    }

    @Override
    public Flux<PurchaseResponse> getByStatus(com.smu.league.feign.query.query.GetByStatusQuery query) {
        return purchaseRepository.findByStatus(query.status()).map(this::toResponse);
    }

    @Override
    public PurchaseResponse toResponse(Purchase e) {
        return new PurchaseResponse(
                e.getPurchaseId(),
                e.getPurchaseCode(),
                e.getInvoiceDate(),
                e.getPrice(),
                e.getSupplierCode(),
                e.getSupplierName(),
                e.getUsername(),
                e.getPharmaCode(),
                e.getPharmaName(),
                e.getStatus(),
                e.getLogCreatedAt(),
                e.getLogCreatedDate(),
                e.getLogCreatedMonth(),
                e.getLogCreatedYear()
        );
    }

    @Override
    public Mono<PurchaseAnalyseResponse> analyse(GetByAnalysisQuery query) {
        String groupBy = "day";

        String sFilter = (query.status() != null && !query.status().isEmpty()) ? query.status() : null;
        String pFilter = (query.pharmacyCode() != null && !query.pharmacyCode().isEmpty()) ? query.pharmacyCode() : null;
        String supFilter = null;
        String issuedByFilter = (query.username() != null && !query.username().isEmpty()) ? query.username() : null;

        // 1. Lancement en parallèle
        Mono<PurchaseAnalyseResponse.GlobalKpi> globalKpiMono = purchaseRepository.getGlobalKpi(sFilter, pFilter, supFilter, issuedByFilter, query.start(), query.end());
        Mono<List<PurchaseAnalyseResponse.StatusStat>> statusStatsMono = purchaseRepository.getStatusStats(sFilter, pFilter, supFilter, issuedByFilter, query.start(), query.end()).collectList();
        Mono<List<PurchaseAnalyseResponse.PharmaStat>> pharmaStatsMono = purchaseRepository.getTopPharmas(sFilter, pFilter, supFilter, issuedByFilter, query.start(), query.end()).collectList();
        Mono<List<PurchaseAnalyseResponse.SupplierStat>> supplierStatsMono = purchaseRepository.getTopSuppliers(sFilter, pFilter, supFilter, issuedByFilter, query.start(), query.end()).collectList();
        Mono<List<PurchaseAnalyseResponse.FamilyStat>> familyStatsMono = purchaseRepository.getTopFamilies(sFilter, pFilter, supFilter, issuedByFilter, query.start(), query.end()).collectList();
        Mono<List<PurchaseAnalyseResponse.TimelineStat>> timelineStatsMono = purchaseRepository.getTimelineStats(groupBy, sFilter, pFilter, supFilter, issuedByFilter, query.start(), query.end()).collectList();

        // 2. Max par granularité
        Mono<PurchaseAnalyseResponse.GranularityStat> maxDayMono = purchaseRepository.getMaxRecordByFormat("YYYY-MM-DD", sFilter, pFilter, supFilter, issuedByFilter, query.start(), query.end())
                .defaultIfEmpty(new PurchaseAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<PurchaseAnalyseResponse.GranularityStat> maxWeekMono = purchaseRepository.getMaxRecordByFormat("IYYY-IW", sFilter, pFilter, supFilter, issuedByFilter, query.start(), query.end())
                .defaultIfEmpty(new PurchaseAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<PurchaseAnalyseResponse.GranularityStat> maxMonthMono = purchaseRepository.getMaxRecordByFormat("YYYY-MM", sFilter, pFilter, supFilter, issuedByFilter, query.start(), query.end())
                .defaultIfEmpty(new PurchaseAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<PurchaseAnalyseResponse.GranularityStat> maxYearMono = purchaseRepository.getMaxRecordByFormat("YYYY", sFilter, pFilter, supFilter, issuedByFilter, query.start(), query.end())
                .defaultIfEmpty(new PurchaseAnalyseResponse.GranularityStat("-", 0.0, "0"));

        // 3. Assemblage (10 sources)
        return Mono.zip(
                objects -> {
                    PurchaseAnalyseResponse.GlobalKpi globalKpi = (PurchaseAnalyseResponse.GlobalKpi) objects[0];
                    List<PurchaseAnalyseResponse.StatusStat> statusStats = (List<PurchaseAnalyseResponse.StatusStat>) objects[1];
                    List<PurchaseAnalyseResponse.PharmaStat> pharmaStats = (List<PurchaseAnalyseResponse.PharmaStat>) objects[2];
                    List<PurchaseAnalyseResponse.SupplierStat> supplierStats = (List<PurchaseAnalyseResponse.SupplierStat>) objects[3];
                    List<PurchaseAnalyseResponse.FamilyStat> familyStats = (List<PurchaseAnalyseResponse.FamilyStat>) objects[4];
                    List<PurchaseAnalyseResponse.TimelineStat> timelineStats = (List<PurchaseAnalyseResponse.TimelineStat>) objects[5];
                    PurchaseAnalyseResponse.GranularityStat maxDay = (PurchaseAnalyseResponse.GranularityStat) objects[6];
                    PurchaseAnalyseResponse.GranularityStat maxWeek = (PurchaseAnalyseResponse.GranularityStat) objects[7];
                    PurchaseAnalyseResponse.GranularityStat maxMonth = (PurchaseAnalyseResponse.GranularityStat) objects[8];
                    PurchaseAnalyseResponse.GranularityStat maxYear = (PurchaseAnalyseResponse.GranularityStat) objects[9];

                    List<PurchaseAnalyseResponse.StatusStat> statusStatsCalc = calculateStatusPercentages(statusStats, globalKpi.totalamount());
                    List<PurchaseAnalyseResponse.PharmaStat> pharmaStatsCalc = calculatePharmaPercentages(pharmaStats, globalKpi.totalamount());
                    List<PurchaseAnalyseResponse.SupplierStat> supplierStatsCalc = calculateSupplierPercentages(supplierStats, globalKpi.totalamount());
                    List<PurchaseAnalyseResponse.FamilyStat> familyStatsCalc = calculateFamilyPercentages(familyStats, globalKpi.totalamount());

                    PurchaseAnalyseResponse.MaxRecordsByGranularity maxRecords =
                            new PurchaseAnalyseResponse.MaxRecordsByGranularity(maxDay, maxWeek, maxMonth, maxYear);
                    PurchaseAnalyseResponse.Period period = calculatePeriod(query.start(), query.end());

                    return new PurchaseAnalyseResponse(
                            globalKpi, statusStatsCalc, pharmaStatsCalc, supplierStatsCalc, familyStatsCalc,
                            timelineStats, maxRecords, period
                    );
                },
                globalKpiMono, statusStatsMono, pharmaStatsMono, supplierStatsMono, familyStatsMono,
                timelineStatsMono, maxDayMono, maxWeekMono, maxMonthMono, maxYearMono
        );
    }

    private List<PurchaseAnalyseResponse.StatusStat> calculateStatusPercentages(List<PurchaseAnalyseResponse.StatusStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new PurchaseAnalyseResponse.StatusStat(item.status(), item.count(), item.totalamount(), percentage);
        }).toList();
    }

    private List<PurchaseAnalyseResponse.PharmaStat> calculatePharmaPercentages(List<PurchaseAnalyseResponse.PharmaStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new PurchaseAnalyseResponse.PharmaStat(
                    item.pharmcode(), item.pharmaname(), item.purchasecount(), item.totalamount(), percentage);
        }).toList();
    }

    private List<PurchaseAnalyseResponse.SupplierStat> calculateSupplierPercentages(List<PurchaseAnalyseResponse.SupplierStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new PurchaseAnalyseResponse.SupplierStat(
                    item.suppliercode(), item.suppliername(), item.purchasecount(), item.totalamount(), percentage);
        }).toList();
    }

    private List<PurchaseAnalyseResponse.FamilyStat> calculateFamilyPercentages(List<PurchaseAnalyseResponse.FamilyStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new PurchaseAnalyseResponse.FamilyStat(
                    item.familycode(), item.familyname(), item.purchasecount(), item.totalamount(), percentage);
        }).toList();
    }

    private PurchaseAnalyseResponse.Period calculatePeriod(String start, String end) {
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return new PurchaseAnalyseResponse.Period(start, end, String.valueOf(daysCount));
    }
}