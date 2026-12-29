package com.smu.league.settings.stock.query.api.handler.impl;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.query.query.*;
import com.smu.league.settings.stock.core.model.Stock;
import com.smu.league.settings.stock.query.api.dto.ShelfLotsResponse;
import com.smu.league.settings.stock.query.api.handler.StockQueryHandler;
import com.smu.league.settings.stock.query.api.repository.StockRepository;
import com.smu.league.settings.stock.query.api.response.StockAnalyseResponse;
import com.smu.league.settings.stock.query.api.response.StockResponse;
import com.smu.league.feign.core.payload.FeignPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StockQueryHandlerImpl implements StockQueryHandler {

    private final StockRepository stockRepository;
    private final FeignPayload feignPayload;

    @Override
    public Flux<StockResponse> getAll() {
        return stockRepository.findAll().map(this::toResponse);
    }

    @Override
    public Mono<StockResponse> getByCode(GetByCodeQuery query) {
        return stockRepository.findByStockCode(query.code()).map(this::toResponse);
    }

    @Override
    public Flux<StockResponse> getByStatus(GetByStatusQuery query) {
        return stockRepository.findByStatus(query.status()).map(this::toResponse);
    }

    @Override
    public Flux<StockResponse> getNoExpiredByCodes(GetByCodeQuery query) {
        String today = LocalDate.now().toString();
        return stockRepository.findByPharmaCodeAndExpirationGreaterThanEqualAndQtyGreaterThan(query.code(), today, 0).map(this::toResponse);
    }
//Display Qty in shelf

    @Override
    public Mono<StockResponse> getNoExpiredByShelf(GetByShelfAndPharmaQuery query) {
        String today = LocalDate.now().toString();
        return stockRepository.findByShelfCodeAndPharmaCodeAndExpirationGreaterThanEqualAndQtyGreaterThan(
                query.shelfCode(), query.pharmaCode(),today, 0).map(this::toResponse);
    }



    @Override
    public Flux<StockResponse> getExpiredByShelf(GetByShelfAndPharmaQuery query) {
        String today = LocalDate.now().toString();
        return stockRepository.findByShelfCodeAndPharmaCodeAndExpirationLessThanEqualAndQtyGreaterThan(query.shelfCode(), query.pharmaCode(),today, 0).map(this::toResponse);
    }


    @Override
    public Flux<StockResponse> getExpiredByLot(GetByShelfAndPharmaAndLotQuery query) {
        String today = LocalDate.now().toString();
        return stockRepository.findByShelfCodeAndPharmaCodeAndLotAndStatusAndExpirationLessThanEqual(
                query.shelfCode(), query.pharmaCode(),query.lot(),STATUS.ENABLE.getCode(), today).map(this::toResponse);
    }


    @Override
    public Flux<StockResponse> getNoExpiredByLot(GetByShelfAndPharmaAndLotQuery query) {
        String today = LocalDate.now().toString();
        return stockRepository.findByShelfCodeAndPharmaCodeAndLotAndStatusAndExpirationGreaterThanEqual(
                query.shelfCode(), query.pharmaCode(),query.lot(),STATUS.ENABLE.getCode(), today).map(this::toResponse);
    }
    // handler pour le controller
    @Override
    public Mono<StockResponse> checkStock(GetByCodeQuery query) {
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
    public Flux<StockResponse> getExpiredByCodes(GetByCodeQuery query) {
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
    public Mono<StockAnalyseResponse> analyse(GetByAnalysisQuery query) {
        String groupBy = "day";

        String sFilter = (query.status() != null && !query.status().isEmpty()) ? query.status() : null;
        String uFilter = (query.username() != null && !query.username().isEmpty()) ? query.username() : null;
        String pFilter = (query.pharmacyCode() != null && !query.pharmacyCode().isEmpty()) ? query.pharmacyCode() : null;

        // 1. Lancement de toutes les requêtes d'agrégation en parallèle
        Mono<StockAnalyseResponse.GlobalKpi> globalKpiMono = stockRepository.getGlobalKpi(sFilter, pFilter, query.start(), query.end());

        Mono<List<StockAnalyseResponse.StatusStat>> statusStatsMono = stockRepository.getStatusStats(sFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<StockAnalyseResponse.PharmaStat>> pharmaStatsMono = stockRepository.getTopPharmas(sFilter, pFilter, query.start(), query.end()).collectList();
        Mono<List<StockAnalyseResponse.ProductStat>> productStatsMono = stockRepository.getTopProducts(sFilter, pFilter, query.start(), query.end()).collectList();

        Mono<List<StockAnalyseResponse.TimelineStat>> timelineStatsMono = stockRepository.getTimelineStats(groupBy, sFilter, pFilter, query.start(), query.end()).collectList();

        // 2. Calcul des Max par granularité
        Mono<StockAnalyseResponse.GranularityStat> maxDayMono = stockRepository.getMaxRecordByFormat("YYYY-MM-DD", sFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new StockAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<StockAnalyseResponse.GranularityStat> maxWeekMono = stockRepository.getMaxRecordByFormat("IYYY-IW", sFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new StockAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<StockAnalyseResponse.GranularityStat> maxMonthMono = stockRepository.getMaxRecordByFormat("YYYY-MM", sFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new StockAnalyseResponse.GranularityStat("-", 0.0, "0"));
        Mono<StockAnalyseResponse.GranularityStat> maxYearMono = stockRepository.getMaxRecordByFormat("YYYY", sFilter, pFilter, query.start(), query.end())
                .defaultIfEmpty(new StockAnalyseResponse.GranularityStat("-", 0.0, "0"));

        // 3. Assemblage réactif
        return Mono.zip(
                objects -> {
                    StockAnalyseResponse.GlobalKpi globalKpi = (StockAnalyseResponse.GlobalKpi) objects[0];
                    List<StockAnalyseResponse.StatusStat> statusStats = (List<StockAnalyseResponse.StatusStat>) objects[1];
                    List<StockAnalyseResponse.PharmaStat> pharmaStats = (List<StockAnalyseResponse.PharmaStat>) objects[2];
                    List<StockAnalyseResponse.ProductStat> productStats = (List<StockAnalyseResponse.ProductStat>) objects[3];
                    List<StockAnalyseResponse.TimelineStat> timelineStats = (List<StockAnalyseResponse.TimelineStat>) objects[4];
                    StockAnalyseResponse.GranularityStat maxDay = (StockAnalyseResponse.GranularityStat) objects[5];
                    StockAnalyseResponse.GranularityStat maxWeek = (StockAnalyseResponse.GranularityStat) objects[6];
                    StockAnalyseResponse.GranularityStat maxMonth = (StockAnalyseResponse.GranularityStat) objects[7];
                    StockAnalyseResponse.GranularityStat maxYear = (StockAnalyseResponse.GranularityStat) objects[8];

                    List<StockAnalyseResponse.StatusStat> statusStatsCalculated = calculateStatusPercentages(statusStats, globalKpi.totalamount());
                    List<StockAnalyseResponse.PharmaStat> pharmaStatsCalculated = calculatePharmaPercentages(pharmaStats, globalKpi.totalamount());
                    List<StockAnalyseResponse.ProductStat> productStatsCalculated = calculateProductPercentages(productStats, globalKpi.totalamount());

                    StockAnalyseResponse.MaxRecordsByGranularity maxRecords = new StockAnalyseResponse.MaxRecordsByGranularity(
                            maxDay, maxWeek, maxMonth, maxYear
                    );

                    StockAnalyseResponse.Period period = calculatePeriod(query.start(), query.end());

                    return new StockAnalyseResponse(
                            globalKpi, statusStatsCalculated, pharmaStatsCalculated, productStatsCalculated,
                            timelineStats, maxRecords, period
                    );
                },
                globalKpiMono, statusStatsMono, pharmaStatsMono, productStatsMono,
                timelineStatsMono, maxDayMono, maxWeekMono, maxMonthMono, maxYearMono
        );
    }

    private List<StockAnalyseResponse.StatusStat> calculateStatusPercentages(List<StockAnalyseResponse.StatusStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new StockAnalyseResponse.StatusStat(
                    item.status(),
                    item.count(),
                    item.totalamount(),
                    item.totalquantity(),
                    percentage
            );
        }).toList();
    }

    private List<StockAnalyseResponse.PharmaStat> calculatePharmaPercentages(List<StockAnalyseResponse.PharmaStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new StockAnalyseResponse.PharmaStat(
                    item.pharmacode(),
                    item.pharmaname(),
                    item.stockcount(),
                    item.totalamount(),
                    item.totalquantity(),
                    percentage
            );
        }).toList();
    }

    private List<StockAnalyseResponse.ProductStat> calculateProductPercentages(List<StockAnalyseResponse.ProductStat> list, Double totalAmount) {
        double total = totalAmount != null ? totalAmount : 0;
        return list.stream().map(item -> {
            double itemVal = item.totalamount() != null ? item.totalamount() : 0;
            double percentage = total == 0 ? 0 : (itemVal / total) * 100;
            return new StockAnalyseResponse.ProductStat(
                    item.productcode(),
                    item.productname(),
                    item.totalquantity(),
                    item.totalamount(),
                    item.stockcount(),
                    percentage
            );
        }).toList();
    }

    private StockAnalyseResponse.Period calculatePeriod(String start, String end) {
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);
        long daysCount = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return new StockAnalyseResponse.Period(start, end, String.valueOf(daysCount));
    }

    private StockResponse toResponse(Stock e) {
        return new StockResponse(e.getStockId(), e.getStockCode(), e.getProductCode(), e.getProductName(),
                e.getShelfCode(), e.getShelfName(),



                e.getLot(),



                e.getFamilyCode(), e.getFamilyName(),
                e.getUnitCode(), e.getUnitName(), e.getTypeCode(), e.getTypeName(), e.getPackageCode(), e.getPackageName(),
                e.getDosage(), e.getQty(), e.getAmount(), e.getRecordDate(),
                e.getPharmaCode(), e.getPharmaName(), e.getExpiration(), e.getStatus(), e.getCreatedDate(),
                e.getCreatedAt(), e.getCreatedMonth(), e.getCreatedYear(),
                "¦"+e.getRecordDate() + "¦" +e.getLot() + "¦" +e.getProductCode() + "¦" +e.getProductName() + "¦" + e.getProductName() + "¦" +
                        e.getCreatedAt() + "¦" +   e.getAmount() + "¦" +   e.getFamilyCode() + "¦" + e.getFamilyName() + "¦" +
                        e.getTypeCode() + "¦" +e.getTypeName() + "¦" +e.getUnitCode() + "¦"  +e.getUnitName() + "¦" +e.getPackageCode() + "¦"
                        + "¦" +e.getPackageName() + "¦"+ "¦" +e.getDosage() + "¦"



//                command.invoiceDate() + "¦" + detCommand.lot() + "¦" +


//                                                        command.recordDate() + "¦" + detCommand.productName() + "¦" +
//                                                        LOGCREATED.AT() + "¦" + detCommand.price() / detCommand.qty() + "¦" +
//                                                        detCommand.familyName() + "¦" + detCommand.lot() + "¦" +
//                                                        detCommand.typeName() + "¦" + detCommand.lot() + "¦" +
//                                                        detCommand.packageName() + "¦" +
//                                                        detCommands.size()),

                );
    }

    @Override
    public Flux<ShelfLotsResponse> getShelfsWithLots(String pharmaCode, String status) {
        Flux<Stock> stocksFlux;
        
        if (pharmaCode != null && status != null) {
            stocksFlux = stockRepository.findByPharmaCodeAndStatus(pharmaCode, status);
        } else if (pharmaCode != null) {
            stocksFlux = stockRepository.findByPharmaCode(pharmaCode);
        } else if (status != null) {
            stocksFlux = stockRepository.findByStatus(status);
        } else {
            stocksFlux = stockRepository.findAll();
        }
        
        return stocksFlux
                .collectList()
                .flatMapMany(stocks -> {
                    if (stocks.isEmpty()) {
                        return Flux.empty();
                    }

                    // Group by shelfName
                    Map<String, List<Stock>> groupedByShelf = new LinkedHashMap<>();

                    for (Stock stock : stocks) {
                        String key = stock.getShelfName();
                        if (key != null && !key.isEmpty()) {
                            groupedByShelf.computeIfAbsent(key, k -> new ArrayList<>()).add(stock);
                        }
                    }

                    return Flux.fromIterable(groupedByShelf.entrySet())
                            .map(entry -> {
                                String shelfName = entry.getKey();
                                List<Stock> shelfStocks = entry.getValue();

                                // Group by lot within the shelf and aggregate quantities
                                Map<String, List<Stock>> groupedByLot = shelfStocks.stream()
                                        .collect(Collectors.groupingBy(Stock::getLot));

                                List<ShelfLotsResponse.LotInfo> lots = groupedByLot.entrySet().stream()
                                        .map(lotEntry -> {
                                            String lot = lotEntry.getKey();
                                            List<Stock> lotStocks = lotEntry.getValue();
                                            String productName = lotStocks.get(0).getProductName();
                                            double totalQty = lotStocks.stream()
                                                    .mapToDouble(Stock::getQty)
                                                    .sum();
                                            int stockCount = lotStocks.size();

                                            return ShelfLotsResponse.LotInfo.builder()
                                                    .lot(lot)
                                                    .productName(productName)
                                                    .totalQty(totalQty)
                                                    .stockCount(stockCount)
                                                    .build();
                                        })
                                        .collect(Collectors.toList());

                                return ShelfLotsResponse.builder()
                                        .shelfCode(shelfName)
                                        .shelfName(shelfName)
                                        .lots(lots)
                                        .build();
                            });
                });
    }



}
