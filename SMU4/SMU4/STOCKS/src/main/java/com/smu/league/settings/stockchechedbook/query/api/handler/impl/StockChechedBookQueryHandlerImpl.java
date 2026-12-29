package com.smu.league.settings.stockchechedbook.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByDateAndUserAndPharmacyAndStatusQuery;
import com.smu.league.settings.stockchechedbook.core.model.StockChechedBook;
import com.smu.league.settings.stockchechedbook.query.api.handler.StockChechedBookQueryHandler;
import com.smu.league.settings.stockchechedbook.query.api.repository.StockChechedBookRepository;
import com.smu.league.settings.stockchechedbook.query.api.response.StockChechedBookResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
@Slf4j
public class StockChechedBookQueryHandlerImpl implements StockChechedBookQueryHandler {
    private final StockChechedBookRepository stockChechedBookRepository;

    @Override
    public Flux<StockChechedBookResponse> findAll() {
        return stockChechedBookRepository.findAll()
                .flatMap(stockChechedBook -> Mono.just(getStockChechedBook(stockChechedBook)));
    }

    @Override
    public Mono<StockChechedBookResponse> findByCode(GetByCodeQuery query) {
        return stockChechedBookRepository.findByStockChechedBookCode(query.code())
                .flatMap(stockChechedBook -> Mono.just(getStockChechedBook(stockChechedBook)));
    }

    @Override
    public Flux<StockChechedBookResponse> findByFilters(GetByDateAndUserAndPharmacyAndStatusQuery query
    ) {
        String qtyStatus = query.status();
        String qtyStatusCode = null;
        if (qtyStatus != null && !qtyStatus.trim().isEmpty()) {
            if ("Valide".equalsIgnoreCase(qtyStatus)) {
                qtyStatusCode = "01";
            } else if ("Invalide".equalsIgnoreCase(qtyStatus)) {
                qtyStatusCode = "02";
            }
        }
        log.info("Filter params - dates: {}, pharmacy: {}, username: {}, status: {}, qtyStatusCode: {}",
                query.dates(), query.pharmacy(), query.username(), query.status(), qtyStatusCode);
        return stockChechedBookRepository.findByFilters(query.dates(), query.pharmacy(), query.username(), qtyStatusCode)
                .flatMap(stockChechedBook -> Mono.just(getStockChechedBook(stockChechedBook)));
    }

    private StockChechedBookResponse getStockChechedBook(StockChechedBook stockChechedBook) {
        return new StockChechedBookResponse(
                stockChechedBook.getStockChechedBookId(),
                stockChechedBook.getStockChechedBookCode(),
                stockChechedBook.getShelfCode(),
                stockChechedBook.getShelfName(),
                stockChechedBook.getQty(),
                stockChechedBook.getFoundQty(),
                stockChechedBook.getPharmaCode(),
                stockChechedBook.getPharmaName(),
                stockChechedBook.getStatus(),
                stockChechedBook.getUsername(),
                "01".equals(stockChechedBook.getQtyStatus()) ? "Valide" : "Invalide",
                stockChechedBook.getCreatedDate(),
                stockChechedBook.getCreatedAt(),
                stockChechedBook.getCreatedMonth(),
                stockChechedBook.getCreatedYear()
        );
    }
}
