package com.smu.league.bankAccountWithdraw.query.api.repository;

import com.smu.league.bankAccountWithdraw.core.model.BankAccountWithdraw;
import com.smu.league.bankAccountWithdraw.query.api.response.BankAccountWithdrawAnalyseResponse;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BankAccountWithdrawRepository extends R2dbcRepository<BankAccountWithdraw, String> {

    Mono<Boolean> existsByTransactionNo(@Param("name") String name);

    Mono<BankAccountWithdraw> findByTransactionNo(@Param("name") String name);

    Mono<BankAccountWithdraw> findByBankAccountWithdrawCode(@Param("code") String code);

    @Query("SELECT * FROM bank_account_withdraws ORDER BY bank_account_deposit_code DESC")
    Flux<BankAccountWithdraw> findByCodeDesc();

    String BASE_WHERE = "WHERE (:status IS NULL OR status = :status) " +
            "AND (:username IS NULL OR username = :username) " +
            "AND (:pharmacyCode IS NULL OR pharmacy_code = :pharmacyCode) " +
            "AND log_created_date >= :start AND log_created_date <= :end";

    // 1. Global KPI
    @Query("SELECT CAST(COUNT(*) AS VARCHAR) as totalwithdraws, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, " +
            "CAST(COALESCE(AVG(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as averageamount, " +
            "CAST(COALESCE(MAX(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as maxamount, " +
            "CAST(COALESCE(MIN(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as minamount " +
            "FROM bank_account_withdraws " + BASE_WHERE)
    Mono<BankAccountWithdrawAnalyseResponse.GlobalKpi> getGlobalKpi(String status, String username, String pharmacyCode, String start, String end);

    // 2. Status Stats
    @Query("SELECT status, CAST(COUNT(*) AS VARCHAR) as count, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
            "FROM bank_account_withdraws " + BASE_WHERE + " GROUP BY status")
    Flux<BankAccountWithdrawAnalyseResponse.StatusStat> getStatusStats(String status, String username, String pharmacyCode, String start, String end);

    // 3. Top Pharmas
    @Query("SELECT pharmacy_code as pharmacycode, MAX(pharmacy_name) as pharmacyname, CAST(COUNT(*) AS VARCHAR) as withdrawcount, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
            "FROM bank_account_withdraws " + BASE_WHERE + " GROUP BY pharmacy_code ORDER BY totalamount DESC LIMIT 10")
    Flux<BankAccountWithdrawAnalyseResponse.PharmaStat> getTopPharmas(String status, String username, String pharmacyCode, String start, String end);

    // 4. Top Owners (par account_no)
    @Query("SELECT account_no as accountno, MAX(owner_fullname) as ownerfullname, CAST(COUNT(*) AS VARCHAR) as withdrawcount, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
            "FROM bank_account_withdraws " + BASE_WHERE + " GROUP BY account_no ORDER BY totalamount DESC LIMIT 10")
    Flux<BankAccountWithdrawAnalyseResponse.OwnerStat> getTopOwners(String status, String username, String pharmacyCode, String start, String end);

    // 5. Top Motifs
    @Query("SELECT motif, CAST(COUNT(*) AS VARCHAR) as withdrawcount, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
            "FROM bank_account_withdraws " + BASE_WHERE + " GROUP BY motif ORDER BY totalamount DESC LIMIT 10")
    Flux<BankAccountWithdrawAnalyseResponse.MotifStat> getTopMotifs(String status, String username, String pharmacyCode, String start, String end);

    // 6. Timeline Stats
    @Query("WITH timeline_data AS (" +
            "SELECT log_created_date, " +
            "CASE :groupBy " +
            "  WHEN 'year' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'YYYY') " +
            "  WHEN 'month' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'YYYY-MM') " +
            "  WHEN 'week' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'IYYY-IW') " +
            "  ELSE log_created_date " +
            "END as period, CAST(amount AS DOUBLE PRECISION) as amount " +
            "FROM bank_account_withdraws " + BASE_WHERE +
            ") SELECT period, CAST(COUNT(*) AS VARCHAR) as withdrawcount, " +
            "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
            "FROM timeline_data GROUP BY period ORDER BY period")
    Flux<BankAccountWithdrawAnalyseResponse.TimelineStat> getTimelineStats(String groupBy, String status, String username, String pharmacyCode, String start, String end);

    // 7. Max Records Helper
    @Query("WITH grouped_data AS (" +
            "SELECT TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), :dateFormat) as period, " +
            "CAST(COUNT(*) AS VARCHAR) as withdrawcount, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
            "FROM bank_account_withdraws " + BASE_WHERE + " GROUP BY TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), :dateFormat)" +
            ") SELECT period, totalamount as maxamount, withdrawcount FROM grouped_data ORDER BY totalamount DESC LIMIT 1")
    Mono<BankAccountWithdrawAnalyseResponse.GranularityStat> getMaxRecordByFormat(String dateFormat, String status, String username, String pharmacyCode, String start, String end);
}