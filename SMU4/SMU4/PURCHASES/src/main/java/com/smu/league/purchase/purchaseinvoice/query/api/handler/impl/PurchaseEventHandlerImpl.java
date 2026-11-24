//package com.smu.league.purchase.purchaseinvoice.query.api.handler.impl;
//import com.smu.league.feign.exception.ResourceNotFoundException;
//import com.smu.league.purchase.purchaseinvoice.cmd.api.command.UpdatePurchaseCommand;
//import com.smu.league.purchase.purchaseinvoice.query.api.handler.PurchaseEventHandler;
//import com.smu.league.purchase.purchaseinvoice.query.api.repository.PurchaseRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import reactor.core.publisher.Mono;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class PurchaseEventHandlerImpl implements PurchaseEventHandler {
//
//    private final PurchaseRepository repository;
//    private final PurchasePayload purchasePayload;
//
////    @Override
////    public Mono<Purchase> create(CreatePurchaseCommand command) {
////        return purchasePayload.generateCode()
////                .flatMap(generatedCode -> {
////                    Purchase entity = Purchase.builder()
////                            .purchaseId(UUID.randomUUID().toString())
////                            .purchaseCode(generatedCode)
////                            .villageCode(command.villageCode())
////                            .villageName(command.villageName())
////                            .status( Status.ENABLE.getCode())
////                            .recordDate(command.recordDate() != null ? command.recordDate() : LogCreated.Date())
////                            .amount(command.amount())
////                            .businessName(command.businessName())
////                            .qty(command.qty())
////                            .userCode(command.userCode())
////                            .createdDate(LogCreated.Date())
////                            .createdAt(LogCreated.AT())
////                            .createdMonth(LogCreated.MONTH())
////                            .createdYear(LogCreated.YEAR())
////                            .build();
////                    return repository.save(entity)
////                            .doOnSuccess(saved -> log.info("Purchase created: {}", saved.getPurchaseId()))
////                            .doOnError(err -> log.error("Error creating Purchase: {}", err.getMessage()));
////                });
////    }
//
//    @Override
//    public Mono<Purchase> update(UpdatePurchaseCommand command) {
//        return repository.findById(command.purchaseId())
//                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Purchase", "purchaseId", command.purchaseId())))
//                .flatMap(existing -> {
//                    if (command.purchaseCode() != null) existing.setPurchaseCode(command.purchaseCode());
//                    if (command.villageCode()   != null) existing.setVillageCode(command.villageCode());
//                    if (command.villageName()   != null) existing.setVillageName(command.villageName());
//                    if (command.status()        != null) existing.setStatus(command.status());
//                    if (command.recordDate()    != null) existing.setRecordDate(command.recordDate());
//                    return repository.save(existing)
//                            .doOnSuccess(e -> log.info("Purchase updated: {}", e.getPurchaseId()))
//                            .doOnError(err -> log.error("Error updating Purchase: {}", err.getMessage()));
//                });
//    }
//
//
//}
