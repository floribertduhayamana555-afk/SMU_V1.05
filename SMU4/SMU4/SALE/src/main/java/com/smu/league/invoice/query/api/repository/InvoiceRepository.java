package com.smu.league.invoice.query.api.repository;
import com.smu.league.invoice.core.model.Invoice;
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
    Flux<Invoice> findByUsernameAndPharmaCodeAndRecordDateBetween(String username, String pharmaCode, String startDate, String endDate);
}