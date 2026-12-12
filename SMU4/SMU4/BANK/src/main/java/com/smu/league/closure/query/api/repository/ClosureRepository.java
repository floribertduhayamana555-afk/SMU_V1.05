package com.smu.league.closure.query.api.repository;

import com.smu.league.closure.core.model.Closure;
import com.smu.league.closure.query.api.response.ClosureAnalyseResponse;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClosureRepository extends R2dbcRepository<Closure, String> {

    Mono<Boolean> existsByUsername(@Param("username") String userFullname);

    Mono<Closure> findByUsername(@Param("username") String userFullname);

    Mono<Closure> findByClosureCode(@Param("code") String code);

    @Query("SELECT * FROM closures ORDER BY closure_code DESC")
    Flux<Closure> findByCodeDesc();

    Flux<Closure> findByPharmacyCode(@Param("pharmacyCode") String pharmacyCode);

        String BASE_WHERE = "WHERE (:status IS NULL OR status = :status) " +
                "AND (:username IS NULL OR username = :username) " +
                "AND (:pharmacyCode IS NULL OR pharmacy_code = :pharmacyCode) " +
                "AND log_created_date >= :start AND log_created_date <= :end";

        // 1. Global KPI (Inclut les spécificités Closure : physical_amount, perte, excess)
        @Query("SELECT CAST(COUNT(*) AS VARCHAR) as totalclosures, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, " +
                "CAST(COALESCE(SUM(CAST(physical_amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalphysicalamount, " +
                "CAST(COALESCE(SUM(CAST(perte AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalperte, " +
                "CAST(COALESCE(SUM(CAST(excess AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalexcess, " +
                "CAST(COALESCE(AVG(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as averageamount " +
                "FROM closures " + BASE_WHERE)
        Mono<ClosureAnalyseResponse.GlobalKpi> getGlobalKpi(String status, String username, String pharmacyCode, String start, String end);

        // 2. Status Stats
        @Query("SELECT status, CAST(COUNT(*) AS VARCHAR) as count, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM closures " + BASE_WHERE + " GROUP BY status")
        Flux<ClosureAnalyseResponse.StatusStat> getStatusStats(String status, String username, String pharmacyCode, String start, String end);

        // 3. Top Pharmas
        @Query("SELECT pharmacy_code as pharmacycode, MAX(pharmacy_name) as pharmacyname, CAST(COUNT(*) AS VARCHAR) as closurecount, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM closures " + BASE_WHERE + " GROUP BY pharmacy_code ORDER BY totalamount DESC LIMIT 10")
        Flux<ClosureAnalyseResponse.PharmaStat> getTopPharmas(String status, String username, String pharmacyCode, String start, String end);

        // 4. Timeline Stats
        @Query("WITH timeline_data AS (" +
                "SELECT log_created_date, " +
                "CASE :groupBy " +
                "  WHEN 'year' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'YYYY') " +
                "  WHEN 'month' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'YYYY-MM') " +
                "  WHEN 'week' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'IYYY-IW') " +
                "  ELSE log_created_date " +
                "END as period, CAST(amount AS DOUBLE PRECISION) as amount " +
                "FROM closures " + BASE_WHERE +
                ") SELECT period, CAST(COUNT(*) AS VARCHAR) as closurecount, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM timeline_data GROUP BY period ORDER BY period")
        Flux<ClosureAnalyseResponse.TimelineStat> getTimelineStats(String groupBy, String status, String username, String pharmacyCode, String start, String end);

        // 5. Max Records Helper
        @Query("WITH grouped_data AS (" +
                "SELECT TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), :dateFormat) as period, " +
                "CAST(COUNT(*) AS VARCHAR) as closurecount, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM closures " + BASE_WHERE + " GROUP BY TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), :dateFormat)" +
                ") SELECT period, totalamount as maxamount, closurecount FROM grouped_data ORDER BY totalamount DESC LIMIT 1")
        Mono<ClosureAnalyseResponse.GranularityStat> getMaxRecordByFormat(String dateFormat, String status, String username, String pharmacyCode, String start, String end);
    }