package com.smu.league.invoice.query.api.repository;
import com.smu.league.invoice.core.model.Invoice;
import com.smu.league.invoice.query.api.response.InvoiceAnalyseResponse;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface InvoiceRepository extends R2dbcRepository<Invoice, String> {
    Mono<Invoice> findByInvoiceCode(@Param("code") String code);
    @Query("SELECT * FROM invoices ORDER BY invoice_code DESC")
    Flux<Invoice> findByCodeDesc();
    Flux<Invoice> findByStatusAndUsernameAndPharmaCodeAndRecordDateBetween(String status, String username, String pharmaCode, String startDate, String endDate);
    @Query("SELECT * FROM invoices WHERE (:status IS NULL OR status = :status) AND (:username IS NULL OR username = :username) AND (:pharmaCode IS NULL OR pharma_code = :pharmaCode) AND record_date BETWEEN :startDate AND :endDate")
    Flux<Invoice> findByUsernameAndPharmaCodeAndRecordDateBetween(String status, String username, String pharmaCode, String startDate, String endDate);

    String BASE_WHERE = "WHERE (:status IS NULL OR status = :status) " +
            "AND (:username IS NULL OR username = :username) " +
            "AND (:pharmacyCode IS NULL OR pharma_code = :pharmacyCode) " +
            "AND record_date >= :start AND record_date <= :end";

    // 1. Global KPI
    @Query("SELECT CAST(COUNT(*) AS VARCHAR) as totalinvoices, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, " +
            "CAST(COALESCE(SUM(CAST(qty AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalquantity, " +
            "CAST(COALESCE(AVG(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as averageinvoiceamount, " +
            "CAST(COALESCE(MAX(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as maxinvoiceamount, " +
            "CAST(COALESCE(MIN(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as mininvoiceamount " +
            "FROM invoices " + BASE_WHERE)
    Mono<InvoiceAnalyseResponse.GlobalKpi> getGlobalKpi(String status, String username, String pharmacyCode, String start, String end);

    // 2. Status Stats
    @Query("SELECT status, CAST(COUNT(*) AS VARCHAR) as count, CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, CAST(COALESCE(SUM(CAST(qty AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalquantity " +
            "FROM invoices " + BASE_WHERE + " GROUP BY status")
    Flux<InvoiceAnalyseResponse.StatusStat> getStatusStats(String status, String username, String pharmacyCode, String start, String end);

    // 3. Top Pharmas
    @Query("SELECT pharma_code as pharmacode, MAX(pharma_name) as pharmaname, CAST(COUNT(*) AS VARCHAR) as invoicecount, " +
            "CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, CAST(COALESCE(SUM(CAST(qty AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalquantity " +
            "FROM invoices " + BASE_WHERE + " GROUP BY pharma_code ORDER BY totalamount DESC LIMIT 10")
    Flux<InvoiceAnalyseResponse.PharmaStat> getTopPharmas(String status, String username, String pharmacyCode, String start, String end);

    // 4. Top Drugs (from invoice_dets table)
    @Query("SELECT id.drug_code as drugcode, MAX(id.drug_name) as drugname, CAST(COUNT(*) AS VARCHAR) as invoicecount, " +
            "CAST(COALESCE(SUM(CAST(id.amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount, CAST(COALESCE(SUM(CAST(id.qty AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalquantity " +
            "FROM invoice_dets id INNER JOIN invoices i ON id.invoice_code = i.invoice_code " +
            "WHERE (:status IS NULL OR i.status = :status) " +
            "AND (:username IS NULL OR i.username = :username) " +
            "AND (:pharmacyCode IS NULL OR i.pharma_code = :pharmacyCode) " +
            "AND i.record_date >= :start AND i.record_date <= :end " +
            "GROUP BY id.drug_code ORDER BY totalquantity DESC LIMIT 10")
    Flux<InvoiceAnalyseResponse.DrugStat> getTopDrugs(String status, String username, String pharmacyCode, String start, String end);

    // 5. Timeline Stats (Dynamique selon groupBy)
    @Query("WITH timeline_data AS (" +
            "SELECT record_date, " +
            "CASE :groupBy " +
            "  WHEN 'year' THEN TO_CHAR(TO_DATE(record_date, 'YYYY-MM-DD'), 'YYYY') " +
            "  WHEN 'month' THEN TO_CHAR(TO_DATE(record_date, 'YYYY-MM-DD'), 'YYYY-MM') " +
            "  WHEN 'week' THEN TO_CHAR(TO_DATE(record_date, 'YYYY-MM-DD'), 'IYYY-IW') " +
            "  ELSE record_date " +
            "END as period, CAST(amount AS DOUBLE PRECISION) as amount, CAST(qty AS DOUBLE PRECISION) as qty " +
            "FROM invoices " + BASE_WHERE +
            ") SELECT period, CAST(COUNT(*) AS VARCHAR) as invoicecount, CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount, CAST(COALESCE(SUM(qty), 0) AS DOUBLE PRECISION) as totalquantity " +
            "FROM timeline_data GROUP BY period ORDER BY period")
    Flux<InvoiceAnalyseResponse.TimelineStat> getTimelineStats(String groupBy, String status, String username, String pharmacyCode, String start, String end);

    // 6. Max Records Helper (Pour calculer le max d'une granularité donnée)
    @Query("WITH grouped_data AS (" +
            "SELECT TO_CHAR(TO_DATE(record_date, 'YYYY-MM-DD'), :dateFormat) as period, CAST(COUNT(*) AS VARCHAR) as invoicecount, CAST(COALESCE(SUM(CAST(amount AS DOUBLE PRECISION)), 0) AS DOUBLE PRECISION) as totalamount " +
            "FROM invoices " + BASE_WHERE + " GROUP BY TO_CHAR(TO_DATE(record_date, 'YYYY-MM-DD'), :dateFormat)" +
            ") SELECT period, totalamount as maxamount, invoicecount FROM grouped_data ORDER BY totalamount DESC LIMIT 1")
    Mono<InvoiceAnalyseResponse.GranularityStat> getMaxRecordByFormat(String dateFormat, String status, String username, String pharmacyCode, String start, String end);
}