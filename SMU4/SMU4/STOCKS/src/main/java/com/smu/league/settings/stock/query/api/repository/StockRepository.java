package com.smu.league.settings.stock.query.api.repository;

import com.smu.league.settings.stock.core.model.Stock;
import com.smu.league.settings.stock.query.api.response.StockAnalyseResponse;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface StockRepository extends ReactiveCrudRepository<Stock, String> {

    Mono<Boolean> existsByProductCodeAndPharmaCodeAndStatusAndQtyGreaterThan(String productCode, String pharmaCode, String status, double qty);

    @Query("SELECT * FROM stocks ORDER BY stock_code DESC")
    Flux<Stock> findByCodeDesc();
    Flux<Stock> findTopByOrderByStockCodeDesc();

    Mono<Stock> findByStockCode(String stockCode);

    Flux<Stock> findByStatus(String status);

    Mono<Boolean> existsByProductCodeAndPharmaCodeAndExpiration(String productCode, String pharmaCode, String expiration);

    Mono<Stock> findByProductCodeAndPharmaCodeAndExpiration(String productCode, String pharmaCode, String expiration);

    Mono<Boolean> existsByProductCode(String productCode, String perishableType);

    Flux<Stock> findByProductCodeAndPharmaCode(String productCode, String pharmaCode);

    Flux<Stock> findByProductCodeAndPharmaCodeAndStatus(String productCode, String pharmaCode, String status);

    Flux<Stock> findByPharmaCodeAndExpirationLessThanEqual(String pharmaCode, String expiration);

    Flux<Stock> findByPharmaCodeAndExpirationGreaterThanEqualAndQtyGreaterThan(String pharmaCode, String expiration, double qty);


    Flux<Stock> findByProductCodeAndStatusAndExpirationGreaterThanEqual(String pharmaCode, String status, String expiration);

    Flux<Stock> findByPharmaCodeAndProductCodeAndStatusAndExpirationGreaterThanEqual(
            String pharmaCode, String productCode, String status, String expiration
    );

    Flux<Stock> findByPharmaCodeAndProductCodeAndStatusAndExpirationLessThanEqual(
            String pharmaCode, String productCode, String status, String expiration
    );




    // Shelf

    Mono<Stock> findByShelfCodeAndPharmaCodeAndExpirationGreaterThanEqualAndQtyGreaterThan
            (String shelfCode,String pharmaCode, String expiration, double qty);

    Flux<Stock> findByShelfCodeAndPharmaCodeAndExpirationLessThanEqualAndQtyGreaterThan(String shelfCode,String pharmaCode, String expiration, double qty);



    Flux<Stock> findByShelfCodeAndPharmaCodeAndLotAndStatusAndExpirationLessThanEqual(
            String shelfCode,String pharmaCode, String lot, String status, String expiration);



    Flux<Stock> findByShelfCodeAndPharmaCodeAndLotAndStatusAndExpirationGreaterThanEqual(
            String shelfCode,String pharmaCode, String lot, String status, String expiration);


    Flux<Stock> findByPharmaCodeAndLotAndStatusAndExpirationGreaterThanEqual(String pharmaCode, String lot, String status, String expiration);


    // ... vos autres méthodes existantes ...

    String BASE_WHERE = "WHERE (:status IS NULL OR status = :status) " +
            "AND (:pharmacyCode IS NULL OR pharma_code = :pharmacyCode) " +
            "AND created_date >= :start AND created_date <= :end";

    @Query("SELECT CAST(COUNT(*) AS VARCHAR) as totalstockitems, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, " +
            "CAST(COALESCE(SUM(CAST(qty AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalquantity, " +
            "CAST(COALESCE(AVG(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as averageamount, " +
            "CAST(COALESCE(MAX(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as maxamount, " +
            "CAST(COALESCE(MIN(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as minamount " +
            "FROM stocks " + BASE_WHERE)
    Mono<StockAnalyseResponse.GlobalKpi> getGlobalKpi(String status, String pharmacyCode, String start, String end);

    @Query("SELECT status, CAST(COUNT(*) AS VARCHAR) as count, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, " +
            "CAST(COALESCE(SUM(CAST(qty AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalquantity " +
            "FROM stocks " + BASE_WHERE + " GROUP BY status")
    Flux<StockAnalyseResponse.StatusStat> getStatusStats(String status, String pharmacyCode, String start, String end);

    @Query("SELECT pharma_code as pharmacode, MAX(pharma_name) as pharmaname, CAST(COUNT(*) AS VARCHAR) as stockcount, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, " +
            "CAST(COALESCE(SUM(CAST(qty AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalquantity " +
            "FROM stocks " + BASE_WHERE + " GROUP BY pharma_code ORDER BY totalamount DESC LIMIT 10")
    Flux<StockAnalyseResponse.PharmaStat> getTopPharmas(String status, String pharmacyCode, String start, String end);

    @Query("SELECT product_code as productcode, MAX(product_name) as productname, CAST(COUNT(*) AS VARCHAR) as stockcount, " +
            "CAST(COALESCE(SUM(CAST(qty AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalquantity, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
            "FROM stocks " + BASE_WHERE + " GROUP BY product_code ORDER BY totalquantity DESC LIMIT 10")
    Flux<StockAnalyseResponse.ProductStat> getTopProducts(String status, String pharmacyCode, String start, String end);

    @Query("WITH timeline_data AS (" +
            "SELECT created_date, " +
            "CASE :groupBy " +
            "  WHEN 'year' THEN TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), 'YYYY') " +
            "  WHEN 'month' THEN TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), 'YYYY-MM') " +
            "  WHEN 'week' THEN TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), 'IYYY-IW') " +
            "  ELSE created_date " +
            "END as period, CAST(amount AS DOUBLE PRECISION) as amount, CAST(qty AS DOUBLE PRECISION) as qty " +
            "FROM stocks " + BASE_WHERE +
            ") SELECT period, CAST(COUNT(*) AS VARCHAR) as stockcount, " +
            "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount, " +
            "CAST(COALESCE(SUM(qty), 0) AS DOUBLE PRECISION) as totalquantity " +
            "FROM timeline_data GROUP BY period ORDER BY period")
    Flux<StockAnalyseResponse.TimelineStat> getTimelineStats(String groupBy, String status, String pharmacyCode, String start, String end);

    @Query("WITH grouped_data AS (" +
            "SELECT TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), :dateFormat) as period, " +
            "CAST(COUNT(*) AS VARCHAR) as stockcount, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
            "FROM stocks " + BASE_WHERE + " GROUP BY TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), :dateFormat)" +
            ") SELECT period, totalamount as maxamount, stockcount FROM grouped_data ORDER BY totalamount DESC LIMIT 1")
    Mono<StockAnalyseResponse.GranularityStat> getMaxRecordByFormat(String dateFormat, String status, String pharmacyCode, String start, String end);

    Flux<Stock> findByPharmaCode(String pharmaCode);

    Flux<Stock> findByPharmaCodeAndStatus(String pharmaCode, String status);

    interface ShelfLotProjection {
        String getShelfCode();
        String getShelfName();
        String getLot();
        String getProductName();
        Double getTotalQty();
        Integer getStockCount();
    }
}