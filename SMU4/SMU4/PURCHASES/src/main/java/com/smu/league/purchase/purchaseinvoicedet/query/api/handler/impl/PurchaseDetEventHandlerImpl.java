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
        return purchasePayload.generateCode().doOnNext(purchaseCode -> log.info("[CREATE] purchaseCode généré = {}", purchaseCode)).flatMap(purchaseCode -> Flux.fromIterable(detCommands).concatMap(detCommand -> purchaseDetPayload.generateCode().doOnNext(detCode -> log.info("[CREATE] detCode généré = {} pour produit {}", detCode, detCommand.productCode())).flatMap(detCode -> {
                    PurchaseDet purchaseDet = PurchaseDet.builder().purchaseDetId(UUID.randomUUID().toString()).purchaseDetCode(detCode).purchaseCode(purchaseCode).pharmaCode(command.pharmaCode()).pharmaName(command.pharmaName()).issuedBy(command.username()).status(STATUS.ENABLE.getCode()).recordDate(command.recordDate() != null ? command.recordDate() : LOGCREATED.DATE()).pa(detCommand.price()).qty(detCommand.qty()).amount(detCommand.price() * detCommand.qty()).logCreatedDate(LOGCREATED.DATE()).logCreatedAt(LOGCREATED.AT()).logCreatedMonth(LOGCREATED.MONTH()).logCreatedYear(LOGCREATED.YEAR()).invoiceNumber(command.invoiceNumber()).invoiceDate(command.invoiceDate()).lot(detCommand.lot() + "_" + LOGCREATED.ATasCODE()).supplierCode(command.supplierCode()).supplierName(command.supplierName()).drugName(detCommand.productName()).drugCode(detCommand.productCode()).expiration(detCommand.expiration()).expirationStatus("01").expirationValidator("").familyCode(detCommand.familyCode()).familyName(detCommand.familyName()).unitCode(detCommand.unitCode()).unitName(detCommand.unitName()).typeCode(detCommand.typeCode()).typeName(detCommand.typeName()).packageCode(detCommand.packageCode()).packageName(detCommand.packageName()).dosage(detCommand.dosage()).build();

                    return feignPayload.verifyProductExistance(new GetByProCodeAndPharmaAndExpirationQuery(detCommand.productCode(), command.pharmaCode(), detCommand.expiration())).defaultIfEmpty(false).flatMap(exists -> {
                        CreateStockCommand stockCommand = new CreateStockCommand(detCommand.productCode(), detCommand.productName(), purchaseCode, detCommand.qty(),
                                detCommand.price() / detCommand.qty(), (command.recordDate() != null ? command.recordDate() : LOGCREATED.DATE()),
                                command.pharmaCode(), command.pharmaName(),
                                (
                                                        command.invoiceDate() + "¦" + detCommand.lot() + "¦" +
                                                        command.recordDate() + "¦" + detCommand.productName() + "¦" +
                                                        LOGCREATED.AT() + "¦" + detCommand.price() / detCommand.qty() + "¦" +
                                                        detCommand.familyName() + "¦" + detCommand.lot() + "¦" +
                                                        detCommand.typeName() + "¦" + detCommand.lot() + "¦" +
                                                        detCommand.packageName() + "¦" +
                                                        detCommands.size()),

                                detCommand.expiration(), detCommand.familyCode(), detCommand.familyName(), detCommand.unitCode(), detCommand.unitName(), detCommand.typeCode(), detCommand.typeName(), detCommand.packageCode(), detCommand.packageName(), detCommand.dosage());
                        Mono<?> stockAction = Boolean.TRUE.equals(exists) ? feignPayload.addInStock(stockCommand) : feignPayload.createStock(stockCommand);
                        return stockAction.thenReturn(purchaseDet);
                    });
                })
                // ✅ SEUL AJOUT : persister le détail IMMÉDIATEMENT
                //    → le prochain generateCode() verra cette ligne en base
                .flatMap(template::insert).doOnNext(savedDet -> log.info("[CREATE] PurchaseDet sauvegardé = {} (produit {})", savedDet.getPurchaseDetCode(), savedDet.getPurchaseDetId()))).collectList().flatMap(savedDets -> {
            Purchase purchase = Purchase.builder().purchaseId(UUID.randomUUID().toString()).purchaseCode(purchaseCode).pharmaCode(command.pharmaCode()).pharmaName(command.pharmaName()).status(STATUS.ENABLE.getCode()).recordDate(command.recordDate() != null ? command.recordDate() : LOGCREATED.DATE()).price(savedDets.stream().mapToDouble(PurchaseDet::getAmount).sum()).qty((long) savedDets.size()).username(command.username()).logCreatedDate(LOGCREATED.DATE()).logCreatedAt(LOGCREATED.AT()).logCreatedMonth(LOGCREATED.MONTH()).logCreatedYear(LOGCREATED.YEAR()).invoiceDate(command.invoiceDate()).supplierCode(command.supplierCode()).supplierName(command.supplierName()).build();

            return template.insert(purchase).doOnNext(saved -> log.info("[CREATE] Purchase sauvegardé = {}", saved.getPurchaseCode())).thenReturn(savedDets.get(0));
        }));
    }

    @Override
    public Mono<PurchaseDet> update(UpdatePurchaseDetCommand command) {
        log.info("[UPDATE] Début mise à jour dynamique pour purchaseDetCode = {}", command.purchaseDetCode());
        return purchaseDetRepository.findByPurchaseDetCode(command.purchaseDetCode()).switchIfEmpty(Mono.error(new ResourceNotFoundException("PurchaseDet", "purchaseDetCode", command.purchaseDetCode()))).flatMap(existing -> {
            log.info("[UPDATE] Mise à jour dynamique PurchaseDet = {}", command.purchaseDetCode());
            if (command.productCode() != null && !command.productCode().isBlank())
                existing.setDrugCode(command.productCode());
            if (command.productName() != null && !command.productName().isBlank())
                existing.setDrugName(command.productName());
            if (command.price() > 0) existing.setPa(command.price());
            if (command.qty() > 0) existing.setQty(command.qty());
            if (command.price() > 0 && command.qty() > 0) existing.setAmount(command.price() * command.qty());
            if (command.expiration() != null && !command.expiration().isBlank())
                existing.setExpiration(command.expiration());
            if (command.lot() != null && !command.lot().isBlank()) existing.setLot(command.lot());
            if (command.unitCode() != null && !command.unitCode().isBlank()) existing.setUnitCode(command.unitCode());
            if (command.unitName() != null && !command.unitName().isBlank()) existing.setUnitName(command.unitName());
            if (command.typeCode() != null && !command.typeCode().isBlank()) existing.setTypeCode(command.typeCode());
            if (command.typeName() != null && !command.typeName().isBlank()) existing.setTypeName(command.typeName());
            if (command.packageCode() != null && !command.packageCode().isBlank())
                existing.setPackageCode(command.packageCode());
            if (command.packageName() != null && !command.packageName().isBlank())
                existing.setPackageName(command.packageName());
            if (command.dosage() != null && !command.dosage().isBlank()) existing.setDosage(command.dosage());
            if (command.familyCode() != null && !command.familyCode().isBlank())
                existing.setFamilyCode(command.familyCode());
            if (command.familyName() != null && !command.familyName().isBlank())
                existing.setFamilyName(command.familyName());
            // Sync stock si nécessaire (produit ou expiration modifié)
            boolean needsStockSync = (command.productCode() != null && !command.productCode().isBlank()) || (command.expiration() != null && !command.expiration().isBlank());
            if (needsStockSync) {
                return feignPayload.verifyProductExistance(new GetByProCodeAndPharmaAndExpirationQuery(existing.getDrugCode(), existing.getPharmaCode(), existing.getExpiration())).defaultIfEmpty(false).flatMap(exists -> {
                    CreateStockCommand stockCommand = new CreateStockCommand(existing.getDrugCode(), existing.getDrugName(), existing.getPurchaseCode(), existing.getQty(), existing.getPa(), existing.getRecordDate() != null ? existing.getRecordDate() : LOGCREATED.DATE(), existing.getPharmaCode(), existing.getPharmaName(), existing.getInvoiceNumber(), existing.getExpiration(), existing.getFamilyCode(), existing.getFamilyName(), existing.getUnitCode(), existing.getUnitName(), existing.getTypeCode(), existing.getTypeName(), existing.getPackageCode(), existing.getPackageName(), existing.getDosage());
                    Mono<?> stockAction = Boolean.TRUE.equals(exists) ? feignPayload.addInStock(stockCommand) : feignPayload.createStock(stockCommand);
                    return stockAction.thenReturn(existing);
                });
            }

            return Mono.just(existing);
        }).flatMap(purchaseDetRepository::save).doOnNext(savedDet -> log.info("[UPDATE] PurchaseDet sauvegardé = {}", savedDet.getPurchaseDetCode())).doOnError(err -> log.error("[UPDATE] Erreur mise à jour PurchaseDet: {}", err.getMessage())).flatMap(savedDet -> {
            // Recalculer et mettre à jour le Purchase parent
            log.info("[UPDATE] Recalcul Purchase parent = {}", savedDet.getPurchaseCode());

            return purchaseRepository.findByPurchaseCode(savedDet.getPurchaseCode()).switchIfEmpty(Mono.error(new ResourceNotFoundException("Purchase", "purchaseCode", savedDet.getPurchaseCode()))).flatMap(existingPurchase -> {
                // Récupérer tous les détails du purchase pour recalculer les totaux
                return purchaseDetRepository.findByPurchaseCode(savedDet.getPurchaseCode()).collectList().flatMap(allDets -> {
                    existingPurchase.setPrice(allDets.stream().mapToDouble(PurchaseDet::getAmount).sum());
                    existingPurchase.setQty((long) allDets.size());

                    return purchaseRepository.save(existingPurchase).doOnNext(saved -> log.info("[UPDATE] Purchase sauvegardé = {}", saved.getPurchaseCode())).doOnError(err -> log.error("[UPDATE] Erreur mise à jour Purchase: {}", err.getMessage())).thenReturn(savedDet);
                });
            });
        });
    }

    @Override
    public Mono<Void> delete() {
        return purchaseDetRepository.deleteAll().then(purchaseRepository.deleteAll());
    }
}
