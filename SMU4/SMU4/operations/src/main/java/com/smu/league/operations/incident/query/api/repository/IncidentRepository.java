package com.smu.league.operations.incident.query.api.repository;
import com.smu.league.operations.incident.core.model.Incident;
import com.smu.league.operations.query.api.response.IncidentAnalyseResponse;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface IncidentRepository extends R2dbcRepository<Incident, String> {
    @Query("SELECT * FROM incidents ORDER BY incident_code DESC")
    Flux<Incident> findByCodeDesc();
    Mono<Incident> findByIncidentCode(String incidentCode);
    Flux<Incident> findByIncidentNameContainingIgnoreCase(String incidentName);
    
    @Query("SELECT * FROM incidents WHERE (:status IS NULL OR status = :status) AND (:username IS NULL OR username = :username) AND (:pharmacyCode IS NULL OR pharma_code = :pharmacyCode) AND (:incidentName IS NULL OR incident_name = :incidentName) AND created_date BETWEEN :start AND :end")
    Flux<Incident> findByStatusAndUsernameAndPharmaCodeAndIncidentNameAndCreatedDateBetween(String status, String username, String pharmacyCode, String incidentName, String start, String end);



        String BASE_WHERE = "WHERE (:status IS NULL OR status = :status) " +
                "AND (:username IS NULL OR username = :username) " +
                "AND (:pharmaCode IS NULL OR pharma_code = :pharmaCode) " +
                "AND created_date >= :start AND created_date <= :end";

        // 1. Global KPI
        @Query("SELECT CAST(COUNT(*) AS VARCHAR) as totalincidents, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount, " +
                "CAST(COALESCE(AVG(amount), 0) AS DOUBLE PRECISION) as averageamount, " +
                "CAST(COALESCE(MAX(amount), 0) AS DOUBLE PRECISION) as maxamount, " +
                "CAST(COALESCE(MIN(amount), 0) AS DOUBLE PRECISION) as minamount, " +
                "CAST(COALESCE(SUM(qty), 0) AS DOUBLE PRECISION) as totalquantity " +
                "FROM incidents " + BASE_WHERE)
        Mono<IncidentAnalyseResponse.GlobalKpi> getGlobalKpi(String status, String username, String pharmaCode, String start, String end);

        // 2. Status Stats
        @Query("SELECT status, CAST(COUNT(*) AS VARCHAR) as count, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM incidents " + BASE_WHERE + " GROUP BY status")
        Flux<IncidentAnalyseResponse.StatusStat> getStatusStats(String status, String username, String pharmaCode, String start, String end);

        // 3. Top Pharmas
        @Query("SELECT pharma_code as pharmcode, MAX(pharma_name) as pharmaname, CAST(COUNT(*) AS VARCHAR) as incidentcount, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM incidents " + BASE_WHERE + " GROUP BY pharma_code ORDER BY totalamount DESC LIMIT 10")
        Flux<IncidentAnalyseResponse.PharmaStat> getTopPharmas(String status, String username, String pharmaCode, String start, String end);

        // 4. Top Users (Déclarants)
        @Query("SELECT username, CAST(COUNT(*) AS VARCHAR) as incidentcount, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM incidents " + BASE_WHERE + " GROUP BY username ORDER BY totalamount DESC LIMIT 10")
        Flux<IncidentAnalyseResponse.UserStat> getTopUsers(String status, String username, String pharmaCode, String start, String end);

        // 5. Top Products (Produits les plus incidentés)
        @Query("SELECT product_code as productcode, MAX(product_name) as productname, CAST(COUNT(*) AS VARCHAR) as incidentcount, " +
                "CAST(COALESCE(SUM(qty), 0) AS DOUBLE PRECISION) as totalquantity, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM incidents " + BASE_WHERE + " GROUP BY product_code ORDER BY totalamount DESC LIMIT 10")
        Flux<IncidentAnalyseResponse.ProductStat> getTopProducts(String status, String username, String pharmaCode, String start, String end);

        // 6. Timeline Stats
        @Query("WITH timeline_data AS (" +
                "SELECT created_date, " +
                "CASE :groupBy " +
                "  WHEN 'year' THEN TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), 'YYYY') " +
                "  WHEN 'month' THEN TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), 'YYYY-MM') " +
                "  WHEN 'week' THEN TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), 'IYYY-IW') " +
                "  ELSE created_date " +
                "END as period, amount " +
                "FROM incidents " + BASE_WHERE +
                ") SELECT period, CAST(COUNT(*) AS VARCHAR) as incidentcount, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM timeline_data GROUP BY period ORDER BY period")
        Flux<IncidentAnalyseResponse.TimelineStat> getTimelineStats(String groupBy, String status, String username, String pharmaCode, String start, String end);

        // 7. Max Records Helper
        @Query("WITH grouped_data AS (" +
                "SELECT TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), :dateFormat) as period, " +
                "CAST(COUNT(*) AS VARCHAR) as incidentcount, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM incidents " + BASE_WHERE + " GROUP BY TO_CHAR(TO_DATE(created_date, 'YYYY-MM-DD'), :dateFormat)" +
                ") SELECT period, totalamount as maxamount, incidentcount FROM grouped_data ORDER BY totalamount DESC LIMIT 1")
        Mono<IncidentAnalyseResponse.GranularityStat> getMaxRecordByFormat(String dateFormat, String status, String username, String pharmaCode, String start, String end);
    }


