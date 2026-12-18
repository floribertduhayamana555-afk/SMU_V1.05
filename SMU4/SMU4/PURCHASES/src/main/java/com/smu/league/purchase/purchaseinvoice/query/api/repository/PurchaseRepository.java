package com.smu.league.purchase.purchaseinvoice.query.api.repository;


import com.smu.league.purchase.purchaseinvoice.core.model.Purchase;
import com.smu.league.purchase.purchaseinvoice.query.api.response.PurchaseAnalyseResponse;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface PurchaseRepository extends R2dbcRepository<Purchase, String> {
    @Query("SELECT * FROM purchases ORDER BY purchase_code DESC")
    Flux<Purchase> findByCodeDesc();

    Mono<Purchase> findByPurchaseCode(String purchaseInvoiceCode);

    Flux<Purchase> findByStatus(String status);



        String BASE_WHERE = "WHERE (:status IS NULL OR status = :status) " +
                "AND (:pharmaCode IS NULL OR pharma_code = :pharmaCode) " +
                "AND (:supplierCode IS NULL OR supplier_code = :supplierCode) " +
                "AND (:issuedBy IS NULL OR issued_by = :issuedBy) " +
                "AND log_created_date >= :start AND log_created_date <= :end";

        // 1. Global KPI
        @Query("SELECT CAST(COUNT(*) AS VARCHAR) as totallines, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount, " +
                "CAST(COALESCE(AVG(amount), 0) AS DOUBLE PRECISION) as averageamount, " +
                "CAST(COALESCE(MAX(amount), 0) AS DOUBLE PRECISION) as maxamount, " +
                "CAST(COALESCE(MIN(amount), 0) AS DOUBLE PRECISION) as minamount " +
                "FROM purchase_dets " + BASE_WHERE)
        Mono<PurchaseAnalyseResponse.GlobalKpi> getGlobalKpi(String status, String pharmaCode, String supplierCode, String issuedBy, String start, String end);

        // 2. Status Stats
        @Query("SELECT status, CAST(COUNT(*) AS VARCHAR) as count, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM purchase_dets " + BASE_WHERE + " GROUP BY status")
        Flux<PurchaseAnalyseResponse.StatusStat> getStatusStats(String status, String pharmaCode, String supplierCode, String issuedBy, String start, String end);

        // 3. Top Pharmas
        @Query("SELECT pharma_code as pharmcode, MAX(pharma_name) as pharmaname, CAST(COUNT(*) AS VARCHAR) as purchasecount, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM purchase_dets " + BASE_WHERE + " GROUP BY pharma_code ORDER BY totalamount DESC LIMIT 10")
        Flux<PurchaseAnalyseResponse.PharmaStat> getTopPharmas(String status, String pharmaCode, String supplierCode, String issuedBy, String start, String end);

        // 4. Top Suppliers
        @Query("SELECT supplier_code as suppliercode, MAX(supplier_name) as suppliername, CAST(COUNT(*) AS VARCHAR) as purchasecount, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM purchase_dets " + BASE_WHERE + " GROUP BY supplier_code ORDER BY totalamount DESC LIMIT 10")
        Flux<PurchaseAnalyseResponse.SupplierStat> getTopSuppliers(String status, String pharmaCode, String supplierCode, String issuedBy, String start, String end);

        // 5. Top Families
        @Query("SELECT family_code as familycode, MAX(family_name) as familyname, CAST(COUNT(*) AS VARCHAR) as purchasecount, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM purchase_dets " + BASE_WHERE + " GROUP BY family_code ORDER BY totalamount DESC LIMIT 10")
        Flux<PurchaseAnalyseResponse.FamilyStat> getTopFamilies(String status, String pharmaCode, String supplierCode, String issuedBy, String start, String end);

        // 6. Timeline Stats
        @Query("WITH timeline_data AS (" +
                "SELECT log_created_date, " +
                "CASE :groupBy " +
                "  WHEN 'year' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'YYYY') " +
                "  WHEN 'month' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'YYYY-MM') " +
                "  WHEN 'week' THEN TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), 'IYYY-IW') " +
                "  ELSE log_created_date " +
                "END as period, amount " +
                "FROM purchase_dets " + BASE_WHERE +
                ") SELECT period, CAST(COUNT(*) AS VARCHAR) as purchasecount, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM timeline_data GROUP BY period ORDER BY period")
        Flux<PurchaseAnalyseResponse.TimelineStat> getTimelineStats(String groupBy, String status, String pharmaCode, String supplierCode, String issuedBy, String start, String end);

        // 7. Max Records Helper
        @Query("WITH grouped_data AS (" +
                "SELECT TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), :dateFormat) as period, " +
                "CAST(COUNT(*) AS VARCHAR) as purchasecount, " +
                "CAST(COALESCE(SUM(amount), 0) AS DOUBLE PRECISION) as totalamount " +
                "FROM purchase_dets " + BASE_WHERE + " GROUP BY TO_CHAR(TO_DATE(log_created_date, 'YYYY-MM-DD'), :dateFormat)" +
                ") SELECT period, totalamount as maxamount, purchasecount FROM grouped_data ORDER BY totalamount DESC LIMIT 1")
        Mono<PurchaseAnalyseResponse.GranularityStat> getMaxRecordByFormat(String dateFormat, String status, String pharmaCode, String supplierCode, String issuedBy, String start, String end);
    }