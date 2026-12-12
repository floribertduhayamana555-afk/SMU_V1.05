package com.smu.league.crash.query.api.repository;

import com.smu.league.crash.core.model.Crash;
import com.smu.league.crash.query.api.response.CrashAnalyseResponse;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface CrashRepository extends R2dbcRepository<Crash, String> {

    Mono<Boolean> existsByMotif(@Param("motif") String motif);

    Mono<Crash> findByMotif(@Param("motif") String motif);

    Mono<Crash> findByCrashCode(@Param("code") String code);
    Flux<Crash> findByPharmacyCodeAndStatus(@Param("code") String code,@Param("status") String status);
    Mono<Crash> findByPharmacyCode(@Param("code") String code);

    Flux<Crash> findAllByLogCreatedDateAndUsernameAndPharmacyCodeAndStatus (@Param("logCreatedAt") String logCreatedAt, @Param("username") String username, @Param("pharmacyCode") String pharmacyCode,@Param("status") String status);

    @Query("SELECT * FROM crashes WHERE log_created_date = :logCreatedAt AND username = :username AND pharmacy_code = :pharmacyCode " +
                    "AND status IN (:statuses)")
    Flux<Crash> findAllByLogCreatedDateAndUsernameAndPharmacyCodeAndStatusIn(
            @Param("logCreatedAt") String logCreatedAt, @Param("username") String username, @Param("pharmacyCode")
            String pharmacyCode, @Param("statuses") List<String> statuses);



    @Query("SELECT * FROM crashes ORDER BY crash_code DESC")
    Flux<Crash> findByCodeDesc();

   String BASE_WHERE = "WHERE (:status IS NULL OR status = :status) " +
                "AND (:username IS NULL OR username = :username) " +
                "AND (:pharmacyCode IS NULL OR pharmacy_code = :pharmacyCode) " +
                "AND log_created_date >= :start AND log_created_date <= :end";

        // 1. Global KPI
        @Query("SELECT CAST(COUNT(*) AS VARCHAR) as totalcrashes, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, " +
                "CAST(COALESCE(AVG(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as averageamount, " +
                "CAST(COALESCE(MAX(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as maxamount, " +
                "CAST(COALESCE(MIN(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as minamount " +
                "FROM crashes " + BASE_WHERE)
        Mono<CrashAnalyseResponse.GlobalKpi> getGlobalKpi(String status, String username, String pharmacyCode, String start, String end);

        // 2. Status Stats
        @Query("SELECT status, CAST(COUNT(*) AS VARCHAR) as count, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM crashes " + BASE_WHERE + " GROUP BY status")
        Flux<CrashAnalyseResponse.StatusStat> getStatusStats(String status, String username, String pharmacyCode, String start, String end);

        // 3. Top Pharmas
        @Query("SELECT pharmacy_code as pharmacycode, MAX(pharmacy_name) as pharmacyname, CAST(COUNT(*) AS VARCHAR) as crashcount, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM crashes " + BASE_WHERE + " GROUP BY pharmacy_code ORDER BY totalamount DESC LIMIT 10")
        Flux<CrashAnalyseResponse.PharmaStat> getTopPharmas(String status, String username, String pharmacyCode, String start, String end);

        // 4. Top Motifs (Spécifique aux Crashes)
        @Query("SELECT motif, CAST(COUNT(*) AS VARCHAR) as crashcount, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM crashes " + BASE_WHERE + " GROUP BY motif ORDER BY totalamount DESC LIMIT 10")
        Flux<CrashAnalyseResponse.MotifStat> getTopMotifs(String status, String username, String pharmacyCode, String start, String end);

        // 5. Timeline Stats
        @Query("WITH timeline_data AS (" +
                "SELECT log_created_date, " +
                "CASE :groupBy " +
                "  WHEN 'year' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'YYYY') " +
                "  WHEN 'month' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'YYYY-MM') " +
                "  WHEN 'week' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'IYYY-IW') " +
                "  ELSE log_created_date " +
                "END as period, CAST(amount AS DOUBLE PRECISION) as amount " +
                "FROM crashes " + BASE_WHERE +
                ") SELECT period, CAST(COUNT(*) AS VARCHAR) as crashcount, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM timeline_data GROUP BY period ORDER BY period")
        Flux<CrashAnalyseResponse.TimelineStat> getTimelineStats(String groupBy, String status, String username, String pharmacyCode, String start, String end);

        // 6. Max Records Helper
        @Query("WITH grouped_data AS (" +
                "SELECT TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), :dateFormat) as period, " +
                "CAST(COUNT(*) AS VARCHAR) as crashcount, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM crashes " + BASE_WHERE + " GROUP BY TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), :dateFormat)" +
                ") SELECT period, totalamount as maxamount, crashcount FROM grouped_data ORDER BY totalamount DESC LIMIT 1")
        Mono<CrashAnalyseResponse.GranularityStat> getMaxRecordByFormat(String dateFormat, String status, String username, String pharmacyCode, String start, String end);
    }
