package com.smu.league.controls.control.query.api.repository;

import com.smu.league.controls.control.core.model.Control;
import com.smu.league.controls.control.query.api.response.ControlAnalyseResponse;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ControlRepository extends R2dbcRepository<Control, String> {

    Mono<Boolean> existsByControlName(@Param("controlName") String controlName);

    Mono<Control> findByControlName(@Param("controlName") String controlName);

    Mono<Control> findByControlCode(@Param("code") String code);

    @Query("SELECT * FROM controls ORDER BY control_code DESC")
    Flux<Control> findByCodeDesc();

//
//        String BASE_WHERE = "WHERE (:controlStatus IS NULL OR control_status = :controlStatus) " +
//                    "AND (:controlType IS NULL OR control_type = :controlType) " +
//                "AND (:pharmacyCode IS NULL OR pharmacy_code = :pharmacyCode) " +
//                "AND (:userName IS NULL OR user_name = :userName) " +
//                "AND log_created_date >= :start AND log_created_date <= :end";
//
//        // 1. Global KPI
//        @Query("SELECT CAST(COUNT(*) AS VARCHAR) as totalcontrols, " +
//                "CAST(SUM(CASE WHEN control_status = 'VALIDATED' THEN 1 ELSE 0 END) AS VARCHAR) as validatedcontrols, " +
//                "CAST(COALESCE(SUM(total_purchase_amount), 0) AS DOUBLE PRECISION) as totalpurchaseamount, " +
//                "CAST(COALESCE(SUM(total_sale_amount), 0) AS DOUBLE PRECISION) as totalsaleamount, " +
//                "CAST(COALESCE(SUM(gross_margin), 0) AS DOUBLE PRECISION) as totalgrossmargin, " +
//                "CAST(COALESCE(SUM(net_result), 0) AS DOUBLE PRECISION) as totalnetresult, " +
//                "CAST(COALESCE(SUM(loss_amount), 0) AS DOUBLE PRECISION) as totallossamount, " +
//                "CAST(COALESCE(SUM(incident_count), 0) AS VARCHAR) as totalincidentcount, " +
//                "CAST(COALESCE(SUM(crash_count), 0) AS VARCHAR) as totalcrashcount, " +
//                "CAST(COALESCE(SUM(total_stock_value), 0) AS DOUBLE PRECISION) as totalstockvalue, " +
//                "CAST(COALESCE(AVG(cash_balance), 0) AS DOUBLE PRECISION) as avgcashbalance, " +
//                "CAST(COALESCE(AVG(bank_balance), 0) AS DOUBLE PRECISION) as avgbankbalance " +
//                "FROM controls " + BASE_WHERE)
//        Mono<ControlAnalyseResponse.GlobalKpi> getGlobalKpi(String controlStatus, String controlType, String pharmacyCode, String userName, String start, String end);
//
//        // 2. Status Stats (DRAFT, ONGOING, VALIDATED, REJECTED)
//        @Query("SELECT control_status as controlstatus, CAST(COUNT(*) AS VARCHAR) as count, " +
//                "CAST(COALESCE(SUM(net_result), 0) AS DOUBLE PRECISION) as totalnetresult " +
//                "FROM controls " + BASE_WHERE + " GROUP BY control_status")
//        Flux<ControlAnalyseResponse.StatusStat> getStatusStats(String controlStatus, String controlType, String pharmacyCode, String userName, String start, String end);
//
//        // 3. Type Stats (MONTHLY, QUARTERLY, ANNUAL)
//        @Query("SELECT control_type as controltype, CAST(COUNT(*) AS VARCHAR) as count, " +
//                "CAST(COALESCE(SUM(net_result), 0) AS DOUBLE PRECISION) as totalnetresult, " +
//                "CAST(COALESCE(AVG(gross_margin), 0) AS DOUBLE PRECISION) as avggrossmargin " +
//                "FROM controls " + BASE_WHERE + " GROUP BY control_type")
//        Flux<ControlAnalyseResponse.TypeStat> getTypeStats(String controlStatus, String controlType, String pharmacyCode, String userName, String start, String end);
//
//        // 4. Top Pharmas
//        @Query("SELECT pharmacy_code as pharmcode, MAX(pharmacy_name) as pharmaname, CAST(COUNT(*) AS VARCHAR) as controlcount, " +
//                "CAST(COALESCE(SUM(total_sale_amount), 0) AS DOUBLE PRECISION) as totalsaleamount, " +
//                "CAST(COALESCE(SUM(net_result), 0) AS DOUBLE PRECISION) as totalnetresult, " +
//                "CAST(COALESCE(SUM(loss_amount), 0) AS DOUBLE PRECISION) as totallossamount " +
//                "FROM controls " + BASE_WHERE + " GROUP BY pharmacy_code ORDER BY totalnetresult DESC LIMIT 10")
//        Flux<ControlAnalyseResponse.PharmaStat> getTopPharmas(String controlStatus, String controlType, String pharmacyCode, String userName, String start, String end);
//
//        // 5. Timeline Stats
//        @Query("WITH timeline_data AS (" +
//                "SELECT log_created_date, " +
//                "CASE :groupBy " +
//                "  WHEN 'year' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'YYYY') " +
//                "  WHEN 'month' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'YYYY-MM') " +
//                "  WHEN 'week' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'IYYY-IW') " +
//                "  ELSE log_created_date " +
//                "END as period, total_sale_amount, net_result " +
//                "FROM controls " + BASE_WHERE +
//                ") SELECT period, CAST(COUNT(*) AS VARCHAR) as controlcount, " +
//                "CAST(COALESCE(SUM(total_sale_amount), 0) AS DOUBLE PRECISION) as totalsaleamount, " +
//                "CAST(COALESCE(SUM(net_result), 0) AS DOUBLE PRECISION) as totalnetresult " +
//                "FROM timeline_data GROUP BY period ORDER BY period")
//        Flux<ControlAnalyseResponse.TimelineStat> getTimelineStats(String groupBy, String controlStatus, String controlType, String pharmacyCode, String userName, String start, String end);
//
//        // 6. Max Records Helper
//        @Query("WITH grouped_data AS (" +
//                "SELECT TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), :dateFormat) as period, " +
//                "CAST(COUNT(*) AS VARCHAR) as controlcount, " +
//                "CAST(COALESCE(SUM(net_result), 0) AS DOUBLE PRECISION) as totalnetresult " +
//                "FROM controls " + BASE_WHERE + " GROUP BY TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), :dateFormat)" +
//                ") SELECT period, totalnetresult as maxnetresult, controlcount FROM grouped_data ORDER BY totalnetresult DESC LIMIT 1")
//        Mono<ControlAnalyseResponse.GranularityStat> getMaxRecordByFormat(String dateFormat, String controlStatus, String controlType, String pharmacyCode, String userName, String start, String end);
    }
