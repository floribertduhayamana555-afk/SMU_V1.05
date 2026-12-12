package com.smu.league.operations.operation.query.api.repository;

import com.smu.league.operations.operation.core.model.Operation;
import com.smu.league.operations.query.api.response.OperationAnalyseResponse;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface OperationRepository extends R2dbcRepository<Operation, String> {
    @Query("SELECT * FROM operations ORDER BY operation_code DESC")
    Flux<Operation> findByCodeDesc();

    Mono<Operation> findByOperationCode(String operationCode);

    Flux<Operation> findByOperationNameContainingIgnoreCase(String operationName);



        String BASE_WHERE = "WHERE (:status IS NULL OR status = :status) " +
                "AND (:username IS NULL OR username = :username) " +
                "AND (:pharmaCode IS NULL OR pharma_code = :pharmaCode) " +
                "AND created_date >= :start AND created_date <= :end";

        // 1. Global KPI SQL (3 champs seulement)
        @Query("SELECT CAST(COUNT(*) AS VARCHAR) as totaloperations, " +
                "CAST(COUNT(DISTINCT username) AS VARCHAR) as uniqueusers, " +
                "CAST(COUNT(DISTINCT pharma_code) AS VARCHAR) as uniquepharmas " +
                "FROM operations " + BASE_WHERE)
        Mono<OperationAnalyseResponse.GlobalKpiSql> getGlobalKpi(String status, String username, String pharmaCode, String start, String end);

        // 2. Status Stats
        @Query("SELECT status, CAST(COUNT(*) AS VARCHAR) as count " +
                "FROM operations " + BASE_WHERE + " GROUP BY status")
        Flux<OperationAnalyseResponse.StatusStat> getStatusStats(String status, String username, String pharmaCode, String start, String end);

        // 3. Type Stats (operation_name)
        @Query("SELECT operation_name as operationname, CAST(COUNT(*) AS VARCHAR) as count " +
                "FROM operations " + BASE_WHERE + " GROUP BY operation_name ORDER BY count DESC LIMIT 15")
        Flux<OperationAnalyseResponse.TypeStat> getTypeStats(String status, String username, String pharmaCode, String start, String end);

        // 4. Top Pharmas
        @Query("SELECT pharma_code as pharmcode, MAX(pharma_name) as pharmaname, CAST(COUNT(*) AS VARCHAR) as operationcount " +
                "FROM operations " + BASE_WHERE + " GROUP BY pharma_code ORDER BY operationcount DESC LIMIT 10")
        Flux<OperationAnalyseResponse.PharmaStat> getTopPharmas(String status, String username, String pharmaCode, String start, String end);

        // 5. Top Users
        @Query("SELECT username, CAST(COUNT(*) AS VARCHAR) as operationcount " +
                "FROM operations " + BASE_WHERE + " GROUP BY username ORDER BY operationcount DESC LIMIT 10")
        Flux<OperationAnalyseResponse.UserStat> getTopUsers(String status, String username, String pharmaCode, String start, String end);

        // 6. Timeline Stats
        @Query("WITH timeline_data AS (" +
                "SELECT created_date, " +
                "CASE :groupBy " +
                "  WHEN 'year' THEN TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), 'YYYY') " +
                "  WHEN 'month' THEN TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), 'YYYY-MM') " +
                "  WHEN 'week' THEN TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), 'IYYY-IW') " +
                "  ELSE created_date " +
                "END as period " +
                "FROM operations " + BASE_WHERE +
                ") SELECT period, CAST(COUNT(*) AS VARCHAR) as operationcount " +
                "FROM timeline_data GROUP BY period ORDER BY period")
        Flux<OperationAnalyseResponse.TimelineStat> getTimelineStats(String groupBy, String status, String username, String pharmaCode, String start, String end);

        // 7. Max Records Helper
        @Query("WITH grouped_data AS (" +
                "SELECT TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), :dateFormat) as period, " +
                "CAST(COUNT(*) AS VARCHAR) as operationcount " +
                "FROM operations " + BASE_WHERE + " GROUP BY TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), :dateFormat)" +
                ") SELECT period, operationcount FROM grouped_data ORDER BY operationcount DESC LIMIT 1")
        Mono<OperationAnalyseResponse.GranularityStat> getMaxRecordByFormat(String dateFormat, String status, String username, String pharmaCode, String start, String end);
    }