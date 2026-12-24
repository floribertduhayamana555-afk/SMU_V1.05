package com.smu.league.settings.stock.query.api.handler.impl;
import com.smu.league.feign.cmd.CreateIncidentCommand;
import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.cmd.CreateStockCommand;
import com.smu.league.feign.cmd.UpdateStatusCommand;

import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.feign.exception.ResourceNotFoundException;
import com.smu.league.feign.exception.response.InsufficientStockException;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.stock.cmd.api.command.UpdateQtyStockCommand;
import com.smu.league.settings.stock.cmd.api.command.UpdateStockByShelfCommand;
import com.smu.league.settings.stock.cmd.api.command.UpdateStockCommand;
import com.smu.league.settings.stock.cmd.api.command.UpdateStockShelfByLotCommand;
import com.smu.league.settings.stock.core.model.Stock;
import com.smu.league.settings.stock.core.payload.StockPayload;
import com.smu.league.settings.stock.query.api.handler.StockEventHandler;
import com.smu.league.settings.stock.query.api.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class StockEventHandlerImpl implements StockEventHandler {

    private final StockRepository stockRepository;
    private final StockPayload stockPayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;

    @Override
    public Mono<Stock> create(CreateStockCommand command) {
        return stockPayload.generateCode()
                .flatMap(generatedCode -> {
                    return feignPayload.retreiveDrugData(new GetByCodeQuery(command.productCode())).flatMap(drugData -> {
                        Stock entity = Stock.builder()
                                .stockId(UUID.randomUUID().toString())
                                .stockCode(generatedCode)
                                .pharmaCode(command.pharmaCode())
                                .pharmaName(command.pharmaName())
                                .status(STATUS.ENABLE.getCode())
                                .recordDate(command.recordDate() != null ? command.recordDate() : LOGCREATED.DATE())
                                .amount(command.price())
                                .qty(command.qty())
                                .expiration(command.expiration())
                                .productCode(command.productCode())
                                .productName(command.productName())
                                .shelfCode(drugData.drugResponse().shelfCode())
                                .shelfName(drugData.drugResponse().shelfName())
                                .lot(command.lot())
                                .familyCode(command.familyCode())
                                .familyName(command.familyName())
                                .unitCode(command.unitCode())
                                .unitName(command.unitName())
                                .typeCode(command.typeCode())
                                .typeName(command.typeName())
                                .packageCode(command.packageCode())
                                .packageName(command.packageName())
                                .dosage(command.dosage())
                                .createdDate(LOGCREATED.DATE())
                                .createdAt(LOGCREATED.AT())
                                .createdMonth(LOGCREATED.MONTH())
                                .createdYear(LOGCREATED.YEAR())
                                .build();
                        return template.insert(entity)
                                .doOnSuccess(saved -> log.info("Stock created: {}", saved.getStockId()))
                                .doOnError(err -> log.error("Error creating Stock: {}", err.getMessage()));
                    });
                });
    }


    @Override
    public Mono<Void> sell(UpdateStockCommand command) {
        return stockRepository
                // 1. On récupère la liste (Flux) des lots disponibles
                .findByPharmaCodeAndProductCodeAndStatusAndExpirationGreaterThanEqual(
                        command.pharmaCode(),
                        command.drugCode(),
                        STATUS.ENABLE.getCode(),
                        LOGCREATED.DATE()
                )
                // 2. On trie par date d'expiration (FEFO : First Expired, First Out)
                .sort(Comparator.comparing(Stock::getExpiration))
                // 3. On ne garde que les lots qui ont au moins 1 unité en stock
                .filter(stock -> stock.getQty() > 0)
                // 4. On prend le premier lot qui correspond
                .next()
                // 5. Si aucun lot n'est trouvé
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Stock", "drug", command.drugCode())))
                // 6. On traite le lot trouvé
                .flatMap(existing -> {
                    // Vérifier si la quantité en stock est suffisante
                    if (existing.getQty() < command.qty()) {
                        return Mono.error(new InsufficientStockException(
                                MSGRESP.INSUFFUSANT_QTY,
                                command.drugCode(),
                                existing.getQty(),
                                command.qty()
                        ));
                    }

                    // Décrémenter la quantité
                    existing.setQty(existing.getQty() - command.qty());

                    // Créer l'opération
                    CreateOperationCommand operation = new CreateOperationCommand(
                            OPERATION_NAMES.REMOVE_STOCK.getCode(),
                            String.valueOf(existing.getQty()),
                            String.valueOf(command.qty()),
                            LOGCREATED.DATE(),
                            existing.getPharmaCode(),
                            existing.getPharmaName(),
                            command.username()
                    );

                    return feignPayload.createOperation(operation)
                            .then(stockRepository.save(existing))
                            .doOnSuccess(v -> log.info(
                                    "Stock sold: {} → remaining qty={}",
                                    existing.getStockCode(), existing.getQty()
                            ));
                })
                .then()
                .doOnError(err -> log.error("Error selling stock: {}", err.getMessage()));
    }
    @Override
    public Mono<Void> add(CreateStockCommand command) {
        return stockRepository.findByProductCodeAndPharmaCodeAndExpiration(
                        command.productCode(),command.pharmaCode(), command.expiration())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Stock", "productCode", command.productCode())))
                .flatMap(existing -> {
                    existing.setQty(existing.getQty()+command.qty());
                    CreateOperationCommand operation = new CreateOperationCommand(
                            OPERATION_NAMES.ADD_STOCK.getCode(),
                            String.valueOf(existing.getQty()),
                            String.valueOf(command.qty()),
                            LOGCREATED.DATE(),
                            existing.getPharmaCode(),
                            existing.getPharmaName(),
                            "Jewe");
                    return feignPayload.createOperation(operation).thenReturn(stockRepository.save(existing))
                                    .doOnSuccess(v -> log.info("Stock expired and deleted: {}", existing.getStockCode()));})
                .then()
                .doOnError(err -> log.error("Error updating stock: {}", err.getMessage()));
    }

    //aamaaliorer en utilisant lot
    @Override
    public Mono<Void> validateExpired(UpdateStockByShelfCommand command) {
        return stockRepository.findByShelfCodeAndPharmaCodeAndLotAndStatusAndExpirationLessThanEqual(
                command.shelfCode(),  command.pharmaCode(), command.drugCode(), STATUS.ENABLE.getCode(), LOGCREATED.DATE())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                        "Stock", "drugCode", command.drugCode())))
                .flatMap(existing -> {
                    CreateOperationCommand operation = new CreateOperationCommand(
                            OPERATION_NAMES.UPDATE_STOCK.getCode(),
                            String.valueOf(existing.getQty()),
                            "0",
                            LOGCREATED.DATE(),
                            existing.getPharmaCode(),
                            existing.getPharmaName(),
                            "Jewe");
                    CreateIncidentCommand createIncidentCommand = new CreateIncidentCommand(
                            "Expired",
                            existing.getProductCode(),
                            existing.getProductName(),
                             existing.getAmount(),
                            existing.getQty(),
                            existing.getQty() * existing.getAmount(),
                            LOGCREATED.AT(),
                            existing.getPharmaCode(),
                            existing.getPharmaName(),
                            command.username());
                    return feignPayload.createOperation(operation)
                            .then(feignPayload.createIncident(createIncidentCommand))
                            .thenReturn(stockRepository.delete(existing)
                            .doOnSuccess(v -> log.info("Stock expired and deleted: {}", existing.getStockCode())));})
                .then()
                .doOnError(err -> log.error("Error updating stock: {}", err.getMessage()));
    }

    @Override
    public Mono<Stock> disable(UpdateStatusCommand command) {
        return stockRepository.findByStockCode(command.code())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product", "code", command.code())))
                .flatMap(existing -> {
                    String oldStatus = existing.getStatus();
                    existing.setStatus(STATUS.DISABLE.getCode());
                    return stockRepository.save(existing)
                            .flatMap(savedStock -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.DISABLE_STOCK.getCode(),
                                        oldStatus,
                                        savedStock.getStatus(),
                                        LOGCREATED.DATE(),
                                        savedStock.getPharmaCode(),
                                        savedStock.getPharmaName(),
                                        ""
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedStock);
                            });
                })
                .doOnSuccess(saved -> log.info(" enabled: {}", saved.getProductName()))
                .doOnError(err -> log.error("Error enabled : {}", err.getMessage()));
    }



    @Override
    public Mono<Stock> updateQty(UpdateQtyStockCommand command) {
        return stockRepository.findByPharmaCodeAndProductCodeAndStatusAndExpirationGreaterThanEqual(
                        command.pharmaCode(),
                        command.drugCode(),
                        STATUS.ENABLE.getCode(),
                        command.expiration()
                )
                // ✅ On récupère le premier lot trouvé pour éviter l'erreur "non unique result"
                .next()
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product", "code", command.drugCode())))
                .flatMap(existing -> {
                    String oldQty = String.valueOf(existing.getQty());
                    existing.setQty(command.qty());
                    existing.setExpiration(command.expiration());
                    return stockRepository.save(existing)
                            .flatMap(savedStock -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.UPDATE_STOCK.getCode(),
                                        oldQty,
                                        String.valueOf(savedStock.getQty()),
                                        LOGCREATED.DATE(),
                                        savedStock.getPharmaCode(),
                                        savedStock.getPharmaName(),
                                        ""
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedStock);
                            });
                })
                .doOnSuccess(saved -> log.info("Stock updated: {}", saved.getProductName()))
                .doOnError(err -> log.error("Error updating stock: {}", err.getMessage()));
    }




    @Override
    public Mono<Stock> enable(UpdateStatusCommand command) {
        return stockRepository.findByStockCode(command.code())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product", "code", command.code())))
                .flatMap(existing -> {
                    String oldStatus = existing.getStatus();
                    existing.setStatus(STATUS.ENABLE.getCode());
                    return stockRepository.save(existing)
                            .flatMap(savedStock -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.ENABLE_STOCK.getCode(),
                                        oldStatus,
                                        savedStock.getStatus(),
                                        LOGCREATED.DATE(),
                                        savedStock.getPharmaCode(),
                                        savedStock.getPharmaName(),
                                        ""
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedStock);
                            });
                })
                .doOnSuccess(saved -> log.info(" enabled: {}", saved.getProductName()))
                .doOnError(err -> log.error("Error enabled : {}", err.getMessage()));
    }



    @Override
    public Mono<Void> delete() {
        return stockRepository.deleteAll()
                .doOnSuccess(v -> log.info("All stocks deleted successfully"))
                .doOnError(err -> log.error("Error deleting all stocks: {}", err.getMessage()));
    }


    @Override
    public Flux<Stock> changeShelf(UpdateStockShelfByLotCommand command) {
        return Flux.fromIterable(command.stockLotAndShelfCommands())
                .flatMap(lotAndShelf -> 
                    stockRepository.findByPharmaCodeAndLotAndStatusAndExpirationGreaterThanEqual(
                            command.pharmaCode(), 
                            lotAndShelf.lot(), 
                            STATUS.ENABLE.getCode(), 
                            LOGCREATED.DATE()
                    )
                    .switchIfEmpty(Mono.error(new ResourceNotFoundException("Pharmacy", "lot", lotAndShelf.lot())))
                    .flatMap(existing -> {
                        String oldShelfCode = existing.getShelfCode();
                        existing.setShelfCode(lotAndShelf.shelf());
                        log.info("Updating shelf for product: {}, lot: {}, old shelf: {}, new shelf: {}", 
                                existing.getProductName(), existing.getLot(), oldShelfCode, lotAndShelf.shelf());
                        return stockRepository.save(existing)
                                .flatMap(savedStock -> {
                                    CreateOperationCommand operationCommand = new CreateOperationCommand(
                                            OPERATION_NAMES.UPDATE_STOCK.getCode(),
                                            oldShelfCode,
                                            savedStock.getShelfCode(),
                                            LOGCREATED.DATE(),
                                            savedStock.getPharmaCode(),
                                            savedStock.getPharmaName(),
                                            command.username()
                                    );return feignPayload.createOperation(operationCommand).thenReturn(savedStock);
                                });
                    })
                )
                .doOnNext(saved -> log.info("Shelf updated for product: {}, new shelf: {}", saved.getProductName(), saved.getShelfCode()))
                .doOnError(err -> log.error("Error updating shelf: {}", err.getMessage()));
    }




}
