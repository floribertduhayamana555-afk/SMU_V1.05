package com.smu.league.settings.stockDet.query.api.handler.impl;
import com.smu.league.feign.cmd.CreateIncidentCommand;
import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.cmd.UpdateStatusCommand;

import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.feign.exception.ResourceNotFoundException;
import com.smu.league.feign.exception.response.InsufficientStockException;
import com.smu.league.settings.stockDet.cmd.api.command.CreateStockDetCommand;
import com.smu.league.settings.stockDet.cmd.api.command.UpdateQtyStockDetCommand;
import com.smu.league.settings.stockDet.cmd.api.command.UpdateStockDetCommand;
import com.smu.league.settings.stockDet.core.model.StockDet;
import com.smu.league.settings.stockDet.core.payload.StockDetPayload;
import com.smu.league.settings.stockDet.query.api.handler.StockDetEventHandler;
import com.smu.league.settings.stockDet.query.api.repository.StockDetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class StockDetEventHandlerImpl implements StockDetEventHandler {

    private final StockDetRepository stockRepository;
    private final StockDetRepository repository;
    private final StockDetPayload stockDetPayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;

    @Override
    public Mono<StockDet> create(CreateStockDetCommand command) {
        return stockDetPayload.generateCode()
                .flatMap(generatedCode -> {
                    StockDet entity = StockDet.builder()
                            .stockDetId(UUID.randomUUID().toString())
                            .stockDetCode(generatedCode)
                            .pharmaCode(command.pharmaCode())
                            .pharmaName(command.pharmaName())
                            .status( STATUS.ENABLE.getCode())
                            .recordDate(command.recordDate() != null ? command.recordDate() : LOGCREATED.DATE())
                            .amount(command.price())
                            .qty(command.qty())
                            .expiration(command.expiration())
                            .productCode(command.productCode())
                            .productName(command.productName())
                            .createdDate(LOGCREATED.DATE())
                            .createdAt(LOGCREATED.AT())
                            .createdMonth(LOGCREATED.MONTH())
                            .createdYear(LOGCREATED.YEAR())
                            .build();
                    return template.insert(entity)
                            .doOnSuccess(saved -> log.info("Stock created: {}", saved.getStockDetId()))
                            .doOnError(err -> log.error("Error creating Stock: {}", err.getMessage()));
                });
    }


    @Override
    public Mono<Void> sell(UpdateStockDetCommand command) {
        return stockRepository
                // 1. On récupère la liste (Flux) des lots disponibles
                .findByPharmaCodeAndProductCodeAndStatusAndExpirationGreaterThanEqual(
                        command.pharmaCode(),
                        command.drugCode(),
                        STATUS.ENABLE.getCode(),
                        LOGCREATED.DATE()
                )
                // 2. On trie par date d'expiration (FEFO : First Expired, First Out)
                .sort(Comparator.comparing(StockDet::getExpiration))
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
                                    existing.getStockDetCode(), existing.getQty()
                            ));
                })
                .then()
                .doOnError(err -> log.error("Error selling stock: {}", err.getMessage()));
    }


//    @Override
//    public Mono<Void> sell(UpdateStockCommand command) {
//        return stockRepository
//                .findByPharmaCodeAndProductCodeAndStatusAndExpirationGreaterThanEqual( command.pharmaCode(), command.drugCode(),
//                        Status.ENABLE.getCode(), LogCreated.DATE())
//                .switchIfEmpty(Mono.error(new ResourceNotFoundException(
//                        "Stock", "drug", command.drugCode())))
//                .flatMap(existing -> {
//                    // 1️⃣ stock vide
//                    if (existing.getQty() == 0 || existing.getQty() < 1) {
//                        return Mono.error(new InsufficientStockException(
//                                MSGRESP.STOCK_EMPTY, command.drugCode(), 0, command.qty()));
//                    }
//                    // 2️⃣ quantité insuffisante
//                    if (existing.getQty() - command.qty() < 0) {
//                        return Mono.error(new InsufficientStockException(
//                                MSGRESP.INSUFFUSANT_QTY, command.drugCode(),
//                                existing.getQty(), command.qty()));
//                    }
//                    // 3️⃣ décrément
//                    existing.setQty(existing.getQty() - command.qty());
//
//                    CreateOperationCommand operation = new CreateOperationCommand(
//                            "Sale",
//                            String.valueOf(existing.getQty()),
//                            String.valueOf(command.qty()),
//                            LogCreated.AT(),
//                            existing.getPharmaCode(),
//                            existing.getPharmaName(),
//                            command.username());
//
//                    return feignPayload.createOperation(operation)
//                            .then(stockRepository.save(existing))
//                            .doOnSuccess(v -> log.info(
//                                    "Stock sold: {} → remaining qty={}",
//                                    existing.getStockCode(), existing.getQty()));
//                })
//                .then()
//                .doOnError(err -> log.error("Error selling stock: {}", err.getMessage()));
//    }


    @Override
    public Mono<Void> add(CreateStockDetCommand command) {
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
                                    .doOnSuccess(v -> log.info("Stock expired and deleted: {}", existing.getStockDetCode()));})
                .then()
                .doOnError(err -> log.error("Error updating stock: {}", err.getMessage()));
    }

    @Override
    public Mono<Void> validateExpired(UpdateStockDetCommand command) {
        return stockRepository.findByPharmaCodeAndProductCodeAndStatusAndExpirationLessThanEqual(
                        command.pharmaCode(), command.drugCode(), STATUS.ENABLE.getCode(), LOGCREATED.DATE())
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
                            .doOnSuccess(v -> log.info("Stock expired and deleted: {}", existing.getStockDetCode())));})
                .then()
                .doOnError(err -> log.error("Error updating stock: {}", err.getMessage()));
    }

    @Override
    public Mono<StockDet> disable(UpdateStatusCommand command) {
        return stockRepository.findByStockDetCode(command.code())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product", "code", command.code())))
                .flatMap(existing -> {
                    String oldStatus = existing.getStatus();
                    existing.setStatus(STATUS.DISABLE.getCode());
                    return repository.save(existing)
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
    public Mono<StockDet> updateQty(UpdateQtyStockDetCommand command) {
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


//    @Override
//    public Mono<Stock> updateQty(UpdateQtyStockCommand command) {
//        return stockRepository.findByPharmaCodeAndProductCodeAndStatusAndExpirationGreaterThanEqual( command.pharmaCode(),command.drugCode(), Status.ENABLE.getCode(),command.expiration())
//                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product", "code", command.drugCode())))
//                .flatMap(existing -> {
//                    existing.setQty(command.qty());
//                    existing.setExpiration(command.expiration());
//                    return repository.save(existing);
//                })
//                .doOnSuccess(saved -> log.info(" enabled: {}", saved.getProductName()))
//                .doOnError(err -> log.error("Error enabled : {}", err.getMessage()));
//    }


    @Override
    public Mono<StockDet> enable(UpdateStatusCommand command) {
        return stockRepository.findByStockDetCode(command.code())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product", "code", command.code())))
                .flatMap(existing -> {
                    String oldStatus = existing.getStatus();
                    existing.setStatus(STATUS.ENABLE.getCode());
                    return repository.save(existing)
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
        return stockRepository.deleteAll();
    }
}
