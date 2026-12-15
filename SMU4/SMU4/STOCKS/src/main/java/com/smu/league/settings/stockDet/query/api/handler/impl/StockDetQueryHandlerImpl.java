package com.smu.league.settings.stockDet.query.api.handler.impl;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByProCodeAndPharmaAndExpirationQuery;
import com.smu.league.feign.query.query.GetByStatusQuery;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.settings.stockDet.core.model.StockDet;
import com.smu.league.settings.stockDet.query.api.handler.StockDetQueryHandler;
import com.smu.league.settings.stockDet.query.api.repository.StockDetRepository;
import com.smu.league.settings.stockDet.query.api.response.StockDetAnalyseResponse;
import com.smu.league.settings.stockDet.query.api.response.StockDetResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockDetQueryHandlerImpl implements StockDetQueryHandler {

    private final StockDetRepository stockRepository;
    private final FeignPayload feignPayload;

    @Override
    public Flux<StockDetResponse> getAll() {
        return stockRepository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<StockDetResponse> getByCode(GetByCodeQuery query) {
        return stockRepository.findByStockDetCode(query.code()).map(this::toResponse);
    }

    @Override
    public Flux<StockDetResponse> getByStatus(GetByStatusQuery query) {
        return stockRepository.findByStatus(query.status()).map(this::toResponse);
    }

    @Override
    public Flux<StockDetResponse> getNoExpiredByCodes(GetByCodeQuery query) {
        String today = LocalDate.now().toString();
        return stockRepository.findByPharmaCodeAndExpirationGreaterThanEqualAndQtyGreaterThan(query.code(), today, 0).map(this::toResponse);
    }
    // handler pour le controller
    @Override
    public Mono<StockDetResponse> checkStock(GetByCodeQuery query) {
        String today = LocalDate.now().toString();
        return stockRepository
                .findByProductCodeAndStatusAndExpirationGreaterThanEqual(
                        query.code(),
                        STATUS.ENABLE.getCode(),
                        today)
                .next()
                .map(this::toResponse);
    }


    @Override
    public Flux<StockDetResponse> getExpiredByCodes(GetByCodeQuery query) {
        String today = LocalDate.now().toString();
        return stockRepository.findByPharmaCodeAndExpirationLessThanEqual(query.code(), today)
                .filter(stock -> stock.getExpiration() != null )
                .map(this::toResponse);
    }



    @Override
    public Mono<Boolean> verifyProductExistance(GetByProCodeAndPharmaAndExpirationQuery query) {
        return stockRepository.existsByProductCodeAndPharmaCodeAndExpiration(
                query.productCode(),query.pharmaCode(), query.expiration());
    }


    @Override
    public Mono<StockDetAnalyseResponse> analyse(GetByAnalysisQuery query) {
        String groupBy = "day";

        String sFilter = (query.status() != null && !query.status().isEmpty()) ? query.status() : null;
        String uFilter = (query.username() != null && !query.username().isEmpty()) ? query.username() : null;
        String pFilter = (query.pharmacyCode() != null && !query.pharmacyCode().isEmpty()) ? query.pharmacyCode() : null;

        // 1. Lancement de toutes les requêtes d'agrégation en parallèle
        Mono<StockDetAnalyseResponse.GlobalKpi> globalKpiMono = stockRepository.getGlobalKpi(sFilter, pFilter, query.start(), query.end());

        Mono<List<StockDetAnalyseResponse.StatusStat>> statusStatsMono = stockRepository.getStatusStats(sFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<StockDetAnalyseResponse.PharmaStat>> pharmaStatsMono = stockRepository.getTopPharmas(sFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<StockDetAnalyseResponse.ProductStat>> productStatsMono = stockRepository.getTopProducts(sFilter, pFilter, query.start(), query.end()).collectList();

        Mono<List<StockDetAnalyseResponse.TimelineStat>> timelineStatsMono = stockRepository.getTimelineStats(groupBy, sFilter, pFilter, query.start(), query.end()).collectList();

        // 2. Calcul des Max par granularité
        Mono<StockDetAnalyseResponse.GranularityStat> maxDayMono = stockRepository.getMaxRecordByFormat("YYYY-MM-DD", sFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new StockDetAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<StockDetAnalyseResponse.GranularityStat> maxWeekMono = stockRepository.getMaxRecordByFormat("IYYY-IW", sFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new StockDetAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<StockDetAnalyseResponse.GranularityStat> maxMonthMono = stockRepository.getMaxRecordByFormat("YYYY-MM", sFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new StockDetAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<StockDetAnalyseResponse.GranularityStat> maxYearMono = stockRepository.getMaxRecordByFormat("YYYY", sFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new StockDetAnalyseResponse.GranularityStat("-", 0.0, "0"));

        // 3. Assemblage réactif
        return Mono.zip(
                objects -> {
                    StockDetAnalyseResponse.GlobalKpi globalKpi = (StockDetAnalyseResponse.GlobalKpi) objects[0];
                    List<StockDetAnalyseResponse.StatusStat> statusStats = (List<StockDetAnalyseResponse.StatusStat>) objects[1];
                    List<StockDetAnalyseResponse.PharmaStat> pharmaStats = (List<StockDetAnalyseResponse.PharmaStat>) objects[2];
                    List<StockDetAnalyseResponse.ProductStat> productStats = (List<StockDetAnalyseResponse.ProductStat>) objects[3];
                    List<StockDetAnalyseResponse.TimelineStat> timelineStats = (List<StockDetAnalyseResponse.TimelineStat>) objects[4];
                    StockDetAnalyseResponse.GranularityStat maxDay = (StockDetAnalyseResponse.GranularityStat) objects[5];
                    StockDetAnalyseResponse.GranularityStat maxWeek = (StockDetAnalyseResponse.GranularityStat) objects[6];
                    StockDetAnalyseResponse.GranularityStat maxMonth = (StockDetAnalyseResponse.GranularityStat) objects[7];
                    StockDetAnalyseResponse.GranularityStat maxYear = (StockDetAnalyseResponse.GranularityStat) objects[8];

                    List<StockDetAnalyseResponse.StatusStat> statusStatsCalculated = calculateStatusPercentages(statusStats, globalKpi.totalamount());
                    List<StockDetAnalyseResponse.PharmaStat> pharmaStatsCalculated = calculatePharmaPercentages(pharmaStats, globalKpi.totalamount());
                    List<StockDetAnalyseResponse.ProductStat> productStatsCalculated = calculateProductPercentages(productStats, globalKpi.totalamount());

                    StockDetAnalyseResponse.MaxRecordsByGranularity maxRecords = new StockDetAnalyseResponse.MaxRecordsByGranularity(
                            maxDay, maxWeek, maxMonth, maxYear
                    );

                    StockDetAnalyseResponse.Period period = calculatePeriod(query.start(), query.end());

                    return new StockDetAnalyseResponse(
                            globalKpi, statusStatsCalculated, pharmaStatsCalculated, productStatsCalculated,
                            timelineStats, maxRecords, period
                    );
                },
                globalKpiMono, statusStatsMono, pharmaStatsMono, productStatsMono,
                timelineStatsMono, maxDayMono, maxWeekMono, maxMonthMono, maxYearMono
        );
    }

    private List<StockDetAnalyseResponse.StatusStat> calculateStatusPercentages(List<StockDetAnalyseResponse.StatusStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new StockDetAnalyseResponse.StatusStat(
                    item.status(),
                    item.count(),
                    item.totalamount(),
                    item.totalquantity(),
                    percentage
            );
        }).toList();
    }

    private List<StockDetAnalyseResponse.PharmaStat> calculatePharmaPercentages(List<StockDetAnalyseResponse.PharmaStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new StockDetAnalyseResponse.PharmaStat(
                    item.pharmacode(),
                    item.pharmaname(),
                    item.stockcount(),
                    item.totalamount(),
                    item.totalquantity(),
                    percentage
            );
        }).toList();
    }

    private List<StockDetAnalyseResponse.ProductStat> calculateProductPercentages(List<StockDetAnalyseResponse.ProductStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new StockDetAnalyseResponse.ProductStat(
                    item.productcode(),
                    item.productname(),
                    item.totalquantity(),
                    item.totalamount(),
                    item.stockcount(),
                    percentage
            );
        }).toList();
    }

    private StockDetAnalyseResponse.Period calculatePeriod(String start, String end) {
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return new StockDetAnalyseResponse.Period(start, end, String.valueOf(daysCount));
    }

    private StockDetResponse toResponse(StockDet e) {
        return new StockDetResponse(e.getStockDetId(),
                e.getStockDetCode(), e.getProductCode(), e.getProductName(),
                (e.getQty()), (e.getAmount()),
                e.getRecordDate(),
                e.getPharmaCode(), e.getPharmaName(),
                e.getExpiration(), e.getStatus(), e.getCreatedDate(),
                e.getCreatedAt(), e.getCreatedMonth(), e.getCreatedYear());
    }



}
