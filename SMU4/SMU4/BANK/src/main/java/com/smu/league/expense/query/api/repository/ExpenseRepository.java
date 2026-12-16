package com.smu.league.expense.query.api.repository;

import com.smu.league.expense.core.model.Expense;
import com.smu.league.feign.query.response.ExpenseAnalyseResponse;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ExpenseRepository extends R2dbcRepository<Expense, String> {

    Mono<Expense> findByExpenseCode(@Param("code") String code);

    @Query("SELECT * FROM expenses ORDER BY expense_code DESC")
    Flux<Expense> findByCodeDesc();

        String BASE_WHERE_EXPENSES = "WHERE (:status IS NULL OR status = :status) " +
                "AND (:username IS NULL OR username = :username) " +
                "AND (:pharmaCode IS NULL OR pharma_code = :pharmaCode) " +
                "AND expense_date >= :start AND expense_date <= :end";

        // Filtres sur la table expense_dets (détails)
        String BASE_WHERE_DETS = "WHERE (:status IS NULL OR status = :status) " +
                "AND (:username IS NULL OR username = :username) " +
                "AND (:pharmaCode IS NULL OR pharma_code = :pharmaCode) " +
                "AND expense_date >= :start AND expense_date <= :end";

        // 1. Global KPI (sur expenses, avec CAST car amount est String)
        @Query("SELECT CAST(COUNT(*) AS VARCHAR) as totalexpenses, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, " +
                "CAST(COALESCE(AVG(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as averageamount, " +
                "CAST(COALESCE(MAX(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as maxamount, " +
                "CAST(COALESCE(MIN(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as minamount " +
                "FROM expenses " + BASE_WHERE_EXPENSES)
        Mono<ExpenseAnalyseResponse.GlobalKpi> getGlobalKpi(String status, String username, @Param("pharmaCode") String pharmacyCode, String start, String end);

        // 2. Status Stats
        @Query("SELECT status, CAST(COUNT(*) AS VARCHAR) as count, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM expenses " + BASE_WHERE_EXPENSES + " GROUP BY status")
        Flux<ExpenseAnalyseResponse.StatusStat> getStatusStats(String status, String username, @Param("pharmaCode") String pharmacyCode, String start, String end);

        // 3. Top Pharmas
        @Query("SELECT pharma_code as pharmacode, MAX(pharma_name) as pharmaname, CAST(COUNT(*) AS VARCHAR) as expensecount, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM expenses " + BASE_WHERE_EXPENSES + " GROUP BY pharma_code ORDER BY totalamount DESC LIMIT 10")
        Flux<ExpenseAnalyseResponse.PharmaStat> getTopPharmas(String status, String username, @Param("pharmaCode") String pharmacyCode, String start, String end);

        // 4. Top Expense Types (sur expense_dets)
        @Query("SELECT expense_type_code as expensetypecode, MAX(expense_type_name) as expensetypename, CAST(COUNT(*) AS VARCHAR) as expensecount, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM expense_dets " + BASE_WHERE_DETS + " GROUP BY expense_type_code ORDER BY totalamount DESC LIMIT 10")
        Flux<ExpenseAnalyseResponse.ExpenseTypeStat> getTopExpenseTypes(String status, String username, @Param("pharmaCode") String pharmacyCode, String start, String end);

        // 5. Top Expense Det Names (sur expense_dets)
        @Query("SELECT expense_det_name as expensedetname, CAST(COUNT(*) AS VARCHAR) as expensecount, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM expense_dets " + BASE_WHERE_DETS + " GROUP BY expense_det_name ORDER BY totalamount DESC LIMIT 10")
        Flux<ExpenseAnalyseResponse.ExpenseDetStat> getTopExpenseDets(String status, String username, @Param("pharmaCode") String pharmacyCode, String start, String end);

        // 6. Timeline Stats (sur expenses, axe expense_date)
        @Query("WITH timeline_data AS (" +
                "SELECT expense_date, " +
                "CASE :groupBy " +
                "  WHEN 'year' THEN TO_CHAR(TO_DATE(expense_date, 'YYYY-MM-DD'), 'YYYY') " +
                "  WHEN 'month' THEN TO_CHAR(TO_DATE(expense_date, 'YYYY-MM-DD'), 'YYYY-MM') " +
                "  WHEN 'week' THEN TO_CHAR(TO_DATE(expense_date, 'YYYY-MM-DD'), 'IYYY-IW') " +
                "  ELSE expense_date " +
                "END as period, CAST(amount AS DOUBLE PRECISION) as amount " +
                "FROM expenses " + BASE_WHERE_EXPENSES +
                ") SELECT period, CAST(COUNT(*) AS VARCHAR) as expensecount, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM timeline_data GROUP BY period ORDER BY period")
        Flux<ExpenseAnalyseResponse.TimelineStat> getTimelineStats(String groupBy, String status, String username, @Param("pharmaCode") String pharmacyCode, String start, String end);

        // 7. Max Records Helper
        @Query("WITH grouped_data AS (" +
                "SELECT TO_CHAR(TO_DATE(expense_date, 'YYYY-MM-DD'), :dateFormat) as period, " +
                "CAST(COUNT(*) AS VARCHAR) as expensecount, " +
                "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM expenses " + BASE_WHERE_EXPENSES + " GROUP BY TO_CHAR(TO_DATE(expense_date, 'YYYY-MM-DD'), :dateFormat)" +
                ") SELECT period, totalamount as maxamount, expensecount FROM grouped_data ORDER BY totalamount DESC LIMIT 1")
        Mono<ExpenseAnalyseResponse.GranularityStat> getMaxRecordByFormat(String dateFormat, String status, String username, @Param("pharmaCode") String pharmacyCode, String start, String end);
    }