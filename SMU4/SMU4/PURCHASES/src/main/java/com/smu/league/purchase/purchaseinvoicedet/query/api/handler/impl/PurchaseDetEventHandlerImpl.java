package com.smu.league.purchase.purchaseinvoicedet.query.api.handler.impl;

import com.smu.league.feign.cmd.CreateStockCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.feign.exception.ResourceNotFoundException;
import com.smu.league.feign.query.query.GetByProCodeAndPharmaAndExpirationQuery;
import com.smu.league.purchase.purchaseinvoice.cmd.api.command.CreatePurchaseCommand;
import com.smu.league.purchase.purchaseinvoice.cmd.api.command.UpdatePurchaseCommand;
import com.smu.league.purchase.purchaseinvoice.core.model.Purchase;
import com.smu.league.purchase.purchaseinvoice.core.payload.PurchasePayload;
import com.smu.league.purchase.purchaseinvoice.query.api.repository.PurchaseRepository;
import com.smu.league.purchase.purchaseinvoicedet.cmd.api.command.CreatePurchaseDetCommand;
import com.smu.league.purchase.purchaseinvoicedet.cmd.api.command.UpdatePurchaseDetCommand;
import com.smu.league.purchase.purchaseinvoicedet.core.model.PurchaseDet;
import com.smu.league.purchase.purchaseinvoicedet.core.payload.PurchaseDetPayload;
import com.smu.league.purchase.purchaseinvoicedet.query.api.handler.PurchaseDetEventHandler;
import com.smu.league.purchase.purchaseinvoicedet.query.api.repository.PurchaseDetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PurchaseDetEventHandlerImpl implements PurchaseDetEventHandler {
    private final PurchaseRepository purchaseRepository;
    private final PurchaseDetRepository purchaseDetRepository;
    private final PurchasePayload purchasePayload;
    private final PurchaseDetPayload purchaseDetPayload;
    private final FeignPayload feignPayload;
    private final R2dbcEntityTemplate template;


    @Override
    public Mono<PurchaseDet> create(CreatePurchaseCommand command) {
        List<CreatePurchaseDetCommand> detCommands = command.createPurchaseDetCommands();
        if (detCommands == null || detCommands.isEmpty()) {
            return Mono.error(new IllegalArgumentException("La liste des détails de la facture est vide ou nulle"));
        }
        return purchasePayload.generateCode()
                .doOnNext(purchaseCode -> log.info("[CREATE] purchaseCode généré = {}", purchaseCode))
                .flatMap(purchaseCode ->
                        Flux.fromIterable(detCommands)
                                .concatMap(detCommand ->
                                        purchaseDetPayload.generateCode()
                                                .doOnNext(detCode -> log.info(
                                                        "[CREATE] detCode généré = {} pour produit {}",
                                                        detCode, detCommand.productCode()))
                                                .flatMap(detCode -> {
                                                    PurchaseDet purchaseDet = PurchaseDet.builder()
                                                            .purchaseDetId(UUID.randomUUID().toString())
                                                            .purchaseDetCode(detCode)
                                                            .purchaseCode(purchaseCode)
                                                            .pharmaCode(command.pharmaCode())
                                                            .pharmaName(command.pharmaName())
                                                            .issuedBy(command.username())
                                                            .status(STATUS.ENABLE.getCode())
                                                            .recordDate(command.recordDate() != null ? command.recordDate() : LOGCREATED.DATE())
                                                            .pa(detCommand.price())
                                                            .qty(detCommand.qty())
                                                            .amount(detCommand.price() * detCommand.qty())
                                                            .logCreatedDate(LOGCREATED.DATE())
                                                            .logCreatedAt(LOGCREATED.AT())
                                                            .logCreatedMonth(LOGCREATED.MONTH())
                                                            .logCreatedYear(LOGCREATED.YEAR())
                                                            .invoiceNumber(command.invoiceNumber())
                                                            .invoiceDate(command.invoiceDate())
                                                            .lot(detCommand.lot()+"_"+ LOGCREATED.ATasCODE())
                                                            .supplierCode(command.supplierCode())
                                                            .supplierName(command.supplierName())
                                                            .drugName(detCommand.productName())
                                                            .drugCode(detCommand.productCode())
                                                            .expiration(detCommand.expiration())
                                                            .expirationStatus("01")
                                                            .expirationValidator("")
                                                            .familyCode(detCommand.familyCode())
                                                            .familyName(detCommand.familyName())
                                                            .unitCode(detCommand.unitCode())
                                                            .unitName(detCommand.unitName())
                                                            .typeCode(detCommand.typeCode())
                                                            .typeName(detCommand.typeName())
                                                            .packageCode(detCommand.packageCode())
                                                            .packageName(detCommand.packageName())
                                                            .dosage(detCommand.dosage())
                                                            .build();

                                                    return feignPayload.verifyProductExistance(
                                                                    new GetByProCodeAndPharmaAndExpirationQuery(
                                                                            detCommand.productCode(),
                                                                            command.pharmaCode(),
                                                                            detCommand.expiration()))
                                                            .defaultIfEmpty(false)
                                                            .flatMap(exists -> {
                                                                CreateStockCommand stockCommand = new CreateStockCommand(
                                                                        detCommand.productCode(),
                                                                        detCommand.productName(),
                                                                        purchaseCode,
                                                                        detCommand.qty(),
                                                                        detCommand.price()/detCommand.qty(),
                                                                        ( command.recordDate() != null ? command.recordDate() : LOGCREATED.DATE()),
                                                                        command.pharmaCode(),
                                                                        command.pharmaName(),
                                                                        (command.invoiceDate()+"¦"+
                                                                                detCommand.lot()+"¦"+
                                                                                command.recordDate()+"¦"+
                                                                                detCommand.productName()+"¦"+
                                                                                LOGCREATED.AT()+"¦"+
                                                                                detCommand.price()/detCommand.qty()+"¦"+
                                                                                detCommand.familyName()+"¦"+
                                                                                detCommand.lot()+"¦"+detCommand.typeName()+"¦"+
                                                                                detCommand.lot()+"¦"+detCommand.packageName()+"¦"+

                                                                                detCommands.size()),
                                                                        detCommand.expiration(),
                                                                        detCommand.familyCode(),
                                                                        detCommand.familyName(),
                                                                        detCommand.unitCode(),
                                                                        detCommand.unitName(),
                                                                        detCommand.typeCode(),
                                                                        detCommand.typeName(),
                                                                        detCommand.packageCode(),
                                                                        detCommand.packageName(),
                                                                        detCommand.dosage()
                                                                );
                                                                Mono<?> stockAction = Boolean.TRUE.equals(exists)
                                                                        ? feignPayload.addInStock(stockCommand)
                                                                        : feignPayload.createStock(stockCommand);
                                                                return stockAction.thenReturn(purchaseDet);
                                                            });
                                                })
                                                // ✅ SEUL AJOUT : persister le détail IMMÉDIATEMENT
                                                //    → le prochain generateCode() verra cette ligne en base
                                                .flatMap(template::insert)
                                                .doOnNext(savedDet -> log.info(
                                                        "[CREATE] PurchaseDet sauvegardé = {} (produit {})",
                                                        savedDet.getPurchaseDetCode(),
                                                        savedDet.getPurchaseDetId()))
                                )
                                .collectList()
                                .flatMap(savedDets -> {
                                    Purchase purchase = Purchase.builder()
                                            .purchaseId(UUID.randomUUID().toString())
                                            .purchaseCode(purchaseCode)
                                            .pharmaCode(command.pharmaCode())
                                            .pharmaName(command.pharmaName())
                                            .status(STATUS.ENABLE.getCode())
                                            .recordDate(command.recordDate() != null ? command.recordDate() : LOGCREATED.DATE())
                                            .price(savedDets.stream().mapToDouble(PurchaseDet::getAmount).sum())
                                            .qty((long) savedDets.size())
                                            .username(command.username())
                                            .logCreatedDate(LOGCREATED.DATE())
                                            .logCreatedAt(LOGCREATED.AT())
                                            .logCreatedMonth(LOGCREATED.MONTH())
                                            .logCreatedYear(LOGCREATED.YEAR())
                                            .invoiceDate(command.invoiceDate())
                                            .supplierCode(command.supplierCode())
                                            .supplierName(command.supplierName())
                                            .build();

                                    return template.insert(purchase)
                                            .doOnNext(saved -> log.info(
                                                    "[CREATE] Purchase sauvegardé = {}", saved.getPurchaseCode()))
                                            .thenReturn(savedDets.get(0));
                                })
                );
    }
//
@Override
public Mono<PurchaseDet> update(UpdatePurchaseCommand command) {
    List<UpdatePurchaseDetCommand> detCommands = command.updatePurchaseDetCommands();
    if (detCommands == null || detCommands.isEmpty()) {
        return Mono.error(new IllegalArgumentException("La liste des détails de la facture est vide ou nulle"));
    }
    return Flux.fromIterable(detCommands)
            .concatMap(detCommand ->
                    purchaseDetRepository.findByPurchaseDetCode(detCommand.purchaseDetCode())
                            .switchIfEmpty(Mono.error(new ResourceNotFoundException("PurchaseDet", "purchaseDetCode", detCommand.purchaseDetCode())))
                            .flatMap(existing -> {
                                existing.setDrugCode(detCommand.productCode());
                                existing.setDrugName(detCommand.productName());
                                existing.setPa(detCommand.price());
                                existing.setQty(detCommand.qty());
                                existing.setAmount(detCommand.price() * detCommand.qty());
                                existing.setExpiration(detCommand.expiration());
                                existing.setLot(detCommand.lot());existing.setUnitCode(detCommand.unitCode());
                                existing.setUnitName(detCommand.unitName());
                                existing.setTypeCode(detCommand.typeCode());
                                existing.setTypeName(detCommand.typeName());
                                existing.setPackageCode(detCommand.packageCode());
                                existing.setPackageName(detCommand.packageName());
                                existing.setDosage(detCommand.dosage());
                                existing.setFamilyCode(detCommand.familyCode());
                                existing.setFamilyName((detCommand.familyName()));
                                return purchaseDetRepository.save(existing)
                                        .doOnSuccess(e -> log.info("PurchaseDet updated: {}", e.getPurchaseDetId()))
                                        .doOnError(err -> log.error("Error updating PurchaseDet: {}", err.getMessage()));
                            })
            )
            .collectList()
            // 2️⃣ Recalculer et sauvegarder le Purchase parent
            .flatMap(updatedDets ->
                    purchaseRepository.findByPurchaseCode(command.purchaseCode())
                            .switchIfEmpty(Mono.error(new ResourceNotFoundException(
                                    "Purchase", "purchaseCode", command.purchaseCode())))
                            .flatMap(existingPurchase -> {
                                existingPurchase.setPrice(command.qty());
                                existingPurchase.setInvoiceDate(command.invoiceDate());
                                existingPurchase.setSupplierCode(command.supplierCode());
                                existingPurchase.setSupplierName(command.supplierName());
                                existingPurchase.setRecordDate(command.recordDate() != null ? command.recordDate() : existingPurchase.getRecordDate());
                                existingPurchase.setPrice(updatedDets.stream().mapToDouble(PurchaseDet::getAmount).sum());
                                existingPurchase.setQty((long) updatedDets.size());

                                return purchaseRepository.save(existingPurchase)
                                        .doOnSuccess(e -> log.info("Purchase updated: {}", e.getPurchaseId()))
                                        .doOnError(err -> log.error("Error updating Purchase: {}", err.getMessage()))
                                        .thenReturn(updatedDets.get(0));   // ✅ même retour que ton create
                            })
            );
}
//
//
//    @Override
//    public Mono<PurchaseDet> disable(UpdateStatusCommand command) {
//        return purchaseDetRepository.findByPurchaseDetCode(command.code())
//                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product", "code", command.code())))
//                .flatMap(existing -> {
//                    existing.setStatus(Status.DISABLE.getCode());
//                    return purchaseDetRepository.save(existing);
//                })
//                .doOnSuccess(saved -> log.info(" disable: {}", saved.getRawMaterialName()))
//                .doOnError(err -> log.error("Error disable : {}", err.getMessage()));
//    }
//
//
//
//    @Override
//    public Mono<PurchaseDet> enable(UpdateStatusCommand command) {
//        return purchaseDetRepository.findByPurchaseDetCode(command.code())
//                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product", "code", command.code())))
//                .flatMap(existing -> {
//                    existing.setStatus(Status.ENABLE.getCode());
//                    return purchaseDetRepository.save(existing);
//                })
//                .doOnSuccess(saved -> log.info(" enabled: {}", saved.getRawMaterialName()))
//                .doOnError(err -> log.error("Error enabled : {}", err.getMessage()));
//    }







    @Override
    public Mono<Void> delete() {
        return purchaseDetRepository.deleteAll()
                .then(purchaseRepository.deleteAll());
    }
}
