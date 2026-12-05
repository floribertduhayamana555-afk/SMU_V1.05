package com.smu.league.purchase.purchaseinvoicedet.query.api.repository;

import com.smu.league.purchase.purchaseinvoicedet.core.model.PurchaseDet;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
public interface PurchaseDetRepository extends R2dbcRepository<PurchaseDet, String> {
    @Query("SELECT * FROM purchase_dets ORDER BY purchase_det_code DESC")
    Flux<PurchaseDet> findByCodeDesc();


    Mono<PurchaseDet> findByPurchaseDetCode(String purchaseInvoiceDetCode);

    Flux<PurchaseDet> findByStatus(String status);

    Flux<PurchaseDet> findByPurchaseCode(String purchaseCode);

    Flux<PurchaseDet> findByPurchaseCodeIn(List<String> purchaseCodes);

}
