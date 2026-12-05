package com.smu.league.purchase.purchaseinvoice.query.api.repository;


import com.smu.league.purchase.purchaseinvoice.core.model.Purchase;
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

    Flux<Purchase> findByStatusAndUsernameAndRecordDateBetween(String status, String username, String startDate, String endDate);

}
