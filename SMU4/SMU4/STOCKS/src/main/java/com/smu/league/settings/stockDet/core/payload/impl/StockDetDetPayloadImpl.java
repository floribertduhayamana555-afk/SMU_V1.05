package com.smu.league.settings.stockDet.core.payload.impl;

import com.smu.league.feign.common.CODE;
//import com.smu.league.settings.core.common.Status;
//import com.smu.league.settings.core.common.api.PERISHABLE_TYPE;
//import com.smu.league.settings.core.exception.ResourceNotFoundException;
//import com.smu.league.feign.query.GetByProCodeAndPerisahableQuery;
//import com.smu.league.feign.query.GetValidByProductFromStockQuery;

import com.smu.league.feign.common.PERISHABLE_TYPE;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.exception.ResourceNotFoundException;
import com.smu.league.feign.query.query.GetByProCodeAndPerisahableQuery;
import com.smu.league.feign.query.query.GetValidByProductFromStockQuery;
import com.smu.league.settings.stockDet.core.model.StockDet;
import com.smu.league.settings.stockDet.core.payload.StockDetPayload;
import com.smu.league.settings.stockDet.query.api.repository.StockDetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class StockDetDetPayloadImpl implements StockDetPayload {

    private final StockDetRepository stockRepository;

    @Override
    public Mono<String> generateCode() {
        return stockRepository.count().flatMap(count -> {
            if (count == 0) {
                return Mono.just("S1T1000000000");
            }
            return stockRepository.findTopByOrderByStockDetCodeDesc()
                    .next().map(last -> CODE.generateStockDetCode(last.getStockDetCode()))
                    .defaultIfEmpty("S1T1000000000");
        });
    }

    @Override
    public Flux<Boolean> verifyValidProductFromStock(GetValidByProductFromStockQuery query) {
        return stockRepository.existsByProductCodeAndPharmaCodeAndStatusAndQtyGreaterThan(query.productCode(), query.villageCode(), STATUS.ENABLE.getCode(), query.qty()).flux().defaultIfEmpty(false);
    }
    @Override
    public Mono<Boolean> existsByProductCodeAndPerishableType(GetByProCodeAndPerisahableQuery query) {
        return stockRepository.existsByProductCode(query.productCode(), PERISHABLE_TYPE.NO_PERISHABLE.getCode());
    }


    @Override
    public Mono<Void> deductStockFefo(String productCode, String villageCode, double qtyToDeduct) {
        LocalDate today = LocalDate.now();

        return stockRepository.findByProductCodeAndPharmaCodeAndStatus(
                        productCode, villageCode, STATUS.ENABLE.getCode())
                .filter(s -> s.getQty() > 0)
                // Filtrer les stocks NON périmés
                .filter(s -> {
                    String exp = s.getExpiration();
                    // Pas de date d'expiration → considéré comme non périssable
                    if (exp == null || "N-A".equalsIgnoreCase(exp) || exp.isBlank()) {
                        return true;
                    }
                    try {
                        LocalDate expirationDate = LocalDate.parse(exp);
                        return !expirationDate.isBefore(today); // garde si >= aujourd'hui
                    } catch (DateTimeParseException e) {
                        log.warn(">>> Date d'expiration invalide pour stock={} exp={}, stock ignoré",
                                s.getStockDetCode(), exp);
                        return false;
                    }
                })
                .sort(Comparator.comparing(s ->
                        isNotApplicable(s.getExpiration()) ? "9999-12-31" : s.getExpiration()))
                .collectList()
                .flatMap(stocks -> {
                    if (stocks.isEmpty()) {
                        return Mono.error(new ResourceNotFoundException(
                                "Stock", "productCode", productCode));
                    }
                    double totalDispo = stocks.stream().mapToDouble(StockDet::getQty).sum();
                    if (totalDispo < qtyToDeduct) {
                        return Mono.error(new IllegalArgumentException(
                                "Stock insuffisant pour " + productCode
                                        + " (dispo=" + totalDispo + ", demandé=" + qtyToDeduct + ")"));
                    }
                    double remaining = qtyToDeduct;
                    List<Mono<StockDet>> updates = new ArrayList<>();
                    for (StockDet stockDet : stocks) {
                        if (remaining <= 0) break;
                        double available = stockDet.getQty();
                        double toRemove = Math.min(available, remaining);
                        stockDet.setQty(available - toRemove);
                        remaining -= toRemove;
                        log.info(">>> Déduction FEFO: stock={} exp={} retiré={} reste={}",
                                stockDet.getStockDetCode(), stockDet.getExpiration(), toRemove, stockDet.getQty());
                        updates.add(stockRepository.save(stockDet));
                    }
                    return Flux.merge(updates).then();
                });
    }

    /** Vérifie si la date d'expiration est "N-A" (non applicable) */
    private boolean isNotApplicable(String expiration) {
        return expiration == null
                || expiration.isBlank()
                || "N-A".equalsIgnoreCase(expiration);
    }

    @Override
    public Mono<Void> restoreStock(String productCode, String villageCode, double qtyToRestore) {
        return stockRepository.findByProductCodeAndPharmaCodeAndStatus(
                        productCode, villageCode, STATUS.ENABLE.getCode())
                .filter(s -> s.getQty() > 0)
                .sort(Comparator.comparing(s ->
                        isNotApplicable(s.getExpiration()) ? "9999-12-31" : s.getExpiration()))
                .collectList()
                .flatMap(stocks -> {
                    if (stocks.isEmpty()) {
                        return Mono.error(new ResourceNotFoundException(
                                "Stock", "productCode", productCode));
                    }
                    double remaining = qtyToRestore;
                    List<Mono<StockDet>> updates = new ArrayList<>();
                    for (StockDet stockDet : stocks) {
                        if (remaining <= 0) break;
                        stockDet.setQty(stockDet.getQty() + remaining);
                        remaining = 0;
                        log.info(">>> Restauration stock: stock={} exp={} ajouté={} nouveau_total={}",
                                stockDet.getStockDetCode(), stockDet.getExpiration(), qtyToRestore, stockDet.getQty());
                        updates.add(stockRepository.save(stockDet));
                    }
                    return Flux.merge(updates).then();
                });
    }

}
