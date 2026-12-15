package com.smu.league.settings.stockDet.query.api.repository;

import com.smu.league.settings.stockDet.core.model.StockDet;
import com.smu.league.settings.stockDet.query.api.response.StockDetAnalyseResponse;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface StockDetRepository extends ReactiveCrudRepository<StockDet, String> {

    Mono<Boolean> existsByProductCodeAndPharmaCodeAndStatusAndQtyGreaterThan(String productCode, String pharmaCode, String status, double qty);

    @Query("SELECT * FROM stock_dets ORDER BY stock_det_code DESC")
    Flux<StockDet> findByCodeDesc();
    Flux<StockDet> findTopByOrderByStockDetCodeDesc();

    Mono<StockDet> findByStockDetCode(String stockDetCode);

    Flux<StockDet> findByStatus(String status);

    Mono<Boolean> existsByProductCodeAndPharmaCodeAndExpiration(String productCode, String pharmaCode, String expiration);

    Mono<StockDet> findByProductCodeAndPharmaCodeAndExpiration(String productCode, String pharmaCode, String expiration);

    Mono<Boolean> existsByProductCode(String productCode, String perishableType);

    Flux<StockDet> findByProductCodeAndPharmaCode(String productCode, String pharmaCode);

    Flux<StockDet> findByProductCodeAndPharmaCodeAndStatus(String productCode, String pharmaCode, String status);

    Flux<StockDet> findByPharmaCodeAndExpirationLessThanEqual(String pharmaCode, String expiration);

    Flux<StockDet> findByPharmaCodeAndExpirationGreaterThanEqualAndQtyGreaterThan(String pharmaCode, String expiration, double qty);

    Flux<StockDet> findByProductCodeAndStatusAndExpirationGreaterThanEqual(String pharmaCode, String status, String expiration);

    Flux<StockDet> findByPharmaCodeAndProductCodeAndStatusAndExpirationGreaterThanEqual(
            String pharmaCode, String productCode, String status, String expiration
    );

    Flux<StockDet> findByPharmaCodeAndProductCodeAndStatusAndExpirationLessThanEqual(
            String pharmaCode, String productCode, String status, String expiration
    );

    // ... vos autres méthodes existantes ...

    String BASE_WHERE = "WHERE (:status IS NULL OR status = :status) " +
            "AND (:pharmacyCode IS NULL OR pharma_code = :pharmacyCode) " +
            "AND record_date >= :start AND record_date <= :end";

    @Query("SELECT CAST(COUNT(*) AS VARCHAR) as totalstockitems, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, " +
            "CAST(COALESCE(SUM(CAST(qty AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalquantity, " +
            "CAST(COALESCE(AVG(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as averageamount, " +
            "CAST(COALESCE(MAX(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as maxamount, " +
            "CAST(COALESCE(MIN(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as minamount " +
            "FROM stock_dets " + BASE_WHERE)
    Mono<StockDetAnalyseResponse.GlobalKpi> getGlobalKpi(String status, String pharmacyCode, String start, String end);

    @Query("SELECT status, CAST(COUNT(*) AS VARCHAR) as count, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, " +
            "CAST(COALESCE(SUM(CAST(qty AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalquantity " +
            "FROM stock_dets " + BASE_WHERE + " GROUP BY status")
    Flux<StockDetAnalyseResponse.StatusStat> getStatusStats(String status, String pharmacyCode, String start, String end);

    @Query("SELECT pharma_code as pharmacode, MAX(pharma_name) as pharmaname, CAST(COUNT(*) AS VARCHAR) as stockcount, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, " +
            "CAST(COALESCE(SUM(CAST(qty AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalquantity " +
            "FROM stock_dets " + BASE_WHERE + " GROUP BY pharma_code ORDER BY totalamount DESC LIMIT 10")
    Flux<StockDetAnalyseResponse.PharmaStat> getTopPharmas(String status, String pharmacyCode, String start, String end);

    @Query("SELECT product_code as productcode, MAX(product_name) as productname, CAST(COUNT(*) AS VARCHAR) as stockcount, " +
            "CAST(COALESCE(SUM(CAST(qty AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalquantity, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
            "FROM stock_dets " + BASE_WHERE + " GROUP BY product_code ORDER BY totalquantity DESC LIMIT 10")
    Flux<StockDetAnalyseResponse.ProductStat> getTopProducts(String status, String pharmacyCode, String start, String end);

    @Query("WITH timeline_data AS (" +
            "SELECT record_date, " +
            "CASE :groupBy " +
            "  WHEN 'year' THEN TO_CHAR(TO_DATE(record_date, 'YYYY-MM-DD'), 'YYYY') " +
            "  WHEN 'month' THEN TO_CHAR(TO_DATE(record_date, 'YYYY-MM-DD'), 'YYYY-MM') " +
            "  WHEN 'week' THEN TO_CHAR(TO_DATE(record_date, 'YYYY-MM-DD'), 'IYYY-IW') " +
            "  ELSE record_date " +
            "END as period, CAST(amount AS DOUBLE PRECISION) as amount, CAST(qty AS DOUBLE PRECISION) as qty " +
            "FROM stock_dets " + BASE_WHERE +
            ") SELECT period, CAST(COUNT(*) AS VARCHAR) as stockcount, " +
            "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount, " +
            "CAST(COALESCE(SUM(qty), 0) AS DOUBLE PRECISION) as totalquantity " +
            "FROM timeline_data GROUP BY period ORDER BY period")
    Flux<StockDetAnalyseResponse.TimelineStat> getTimelineStats(String groupBy, String status, String pharmacyCode, String start, String end);

    @Query("WITH grouped_data AS (" +
            "SELECT TO_CHAR(TO_DATE(record_date, 'YYYY-MM-DD'), :dateFormat) as period, " +
            "CAST(COUNT(*) AS VARCHAR) as stockcount, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
            "FROM stock_dets " + BASE_WHERE + " GROUP BY TO_CHAR(TO_DATE(record_date, 'YYYY-MM-DD'), :dateFormat)" +
            ") SELECT period, totalamount as maxamount, stockcount FROM grouped_data ORDER BY totalamount DESC LIMIT 1")
    Mono<StockDetAnalyseResponse.GranularityStat> getMaxRecordByFormat(String dateFormat, String status, String pharmacyCode, String start, String end);
}