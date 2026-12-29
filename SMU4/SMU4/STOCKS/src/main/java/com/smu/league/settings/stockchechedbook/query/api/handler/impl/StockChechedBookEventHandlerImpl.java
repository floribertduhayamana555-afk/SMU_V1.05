package com.smu.league.settings.stockchechedbook.query.api.handler.impl;

import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.settings.stock.core.model.Stock;
import com.smu.league.settings.stock.query.api.repository.StockRepository;
import com.smu.league.settings.stockchechedbook.cmd.api.command.StockChechedBookCreatedCommand;
import com.smu.league.settings.stockchechedbook.cmd.api.command.StockChechedBookUpdatedCommand;
import com.smu.league.settings.stockchechedbook.core.model.StockChechedBook;
import com.smu.league.settings.stockchechedbook.core.payload.StockChechedBookPayload;
import com.smu.league.settings.stockchechedbook.query.api.handler.StockChechedBookEventHandler;
import com.smu.league.settings.stockchechedbook.query.api.repository.StockChechedBookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class StockChechedBookEventHandlerImpl implements StockChechedBookEventHandler {
    private final StockChechedBookRepository stockChechedBookRepository;
    private final StockChechedBookPayload stockChechedBookPayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;
    private final StockRepository stockRepository;

    @Override
    public Mono<ResponseEntity<Void>> create(StockChechedBookCreatedCommand command) {

                    return stockChechedBookPayload.getCode()
                            .zipWith(stockRepository.findByShelfCodeAndPharmaCodeAndExpirationGreaterThanEqualAndQtyGreaterThan(
                                    command.shelfCode(), command.pharmaCode(), LOGCREATED.AT(), 0)
                                    .switchIfEmpty(Mono.error(new RuntimeException("Stock not found for shelfCode: " + command.shelfCode() + " and pharmaCode: " + command.pharmaCode()))))
                            .flatMap(tuple -> {
                                String code = tuple.getT1();
                                Stock stock = tuple.getT2();
                                StockChechedBook stockChechedBook = StockChechedBook.builder()
                                        .stockChechedBookId(UUID.randomUUID().toString())
                                        .stockChechedBookCode(code)
                                        .shelfCode(command.shelfCode())
                                        .shelfName(stock.getShelfName())
                                        .qty(stock.getQty())
                                        .foundQty(command.foundQty())
                                        .pharmaCode(stock.getPharmaCode())
                                        .pharmaName(stock.getPharmaName())
                                        .status(STATUS.ENABLE.getCode())
                                        .qtyStatus("VALIDE".equals(command.qtyStatus()) ? "01" : "02")
                                        .username(command.username())
                                        .createdDate(LOGCREATED.DATE())
                                        .createdAt(LOGCREATED.AT())
                                        .createdMonth(LOGCREATED.MONTH())
                                        .createdYear(LOGCREATED.YEAR())
                                        .build();
                                return template.insert(stockChechedBook);
                            })
                            .doOnNext(saved -> log.info("StockChechedBook created: {}", saved.getStockChechedBookId()))
                            .thenReturn(ResponseEntity.ok().build());
//                });
    }

    @Override
    public Mono<StockChechedBook> update(StockChechedBookUpdatedCommand command) {
        return stockChechedBookRepository.findByStockChechedBookCode(command.code())
                .flatMap(stockChechedBook -> {
                    String oldValue = stockChechedBook.getShelfName();
                    stockChechedBook.setShelfCode(command.shelfCode());
                    stockChechedBook.setShelfName(command.shelfName());
                    stockChechedBook.setQty(command.qty());
                    stockChechedBook.setFoundQty(command.foundQty());
                    stockChechedBook.setPharmaCode(command.pharmaCode());
                    stockChechedBook.setPharmaName(command.pharmaName());
                    stockChechedBook.setStatus(command.status());
                    stockChechedBook.setQtyStatus("VALIDE".equals(command.qtyStatus()) ? "01" : "02");
                    stockChechedBook.setUsername(command.username());
                    return stockChechedBookRepository.save(stockChechedBook)
                            .flatMap(savedStockChechedBook -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.UPDATE_STOCK.getCode(),
                                        oldValue,
                                        savedStockChechedBook.getShelfName(),
                                        LOGCREATED.DATE(),
                                        savedStockChechedBook.getPharmaCode(),
                                        savedStockChechedBook.getPharmaName(),
                                        command.username()
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedStockChechedBook);
                            });
                });
    }
}
