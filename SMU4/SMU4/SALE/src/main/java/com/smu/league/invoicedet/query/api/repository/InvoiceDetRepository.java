package com.smu.league.invoicedet.query.api.repository;
import com.smu.league.invoicedet.core.model.InvoiceDet;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface InvoiceDetRepository extends R2dbcRepository<InvoiceDet, String> {
    Mono<InvoiceDet> findByInvoiceDetCode(@Param("code") String code);
    @Query("SELECT * FROM invoice_dets ORDER BY invoice_det_code DESC")
    Flux<InvoiceDet> findByCodeDetDesc();
    Flux<InvoiceDet> findByInvoiceCodeIn(java.util.List<String> invoiceCodes);
}