package com.smu.league.invoicedet.query.api.handler.impl;
import com.smu.league.feign.cmd.CrashCreatedCommand;
import com.smu.league.feign.cmd.UpdateStockCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.feign.exception.response.StockSellException;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.invoice.cmd.api.command.CreateInvoiceCommand;
import com.smu.league.invoice.core.model.Invoice;
import com.smu.league.invoice.core.payload.InvoicePayload;
import com.smu.league.invoice.query.api.repository.InvoiceRepository;
import com.smu.league.invoicedet.cmd.api.command.CreateInvoiceDetCommand;
import com.smu.league.invoicedet.core.model.InvoiceDet;
import com.smu.league.invoicedet.core.payload.InvoiceDetPayload;
import com.smu.league.invoicedet.query.api.dto.LookupInvoiceDetResponse;
import com.smu.league.invoicedet.query.api.response.InvoiceDetResponse;
import com.smu.league.invoicedet.query.api.handler.InvoiceDetEventHandler;
import com.smu.league.invoicedet.query.api.repository.InvoiceDetRepository;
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
public class InvoiceDetEventHandlerImpl implements InvoiceDetEventHandler {
    private final InvoiceDetPayload invoiceDetPayload;
    private final InvoicePayload invoicePayload;
    private final FeignPayload feignPayload;
    private final R2dbcEntityTemplate template;
    @Override
    public Mono<LookupInvoiceDetResponse> create(CreateInvoiceCommand command) {
        List<CreateInvoiceDetCommand> detCommands = command.createInvoiceDetCommandList();
        if (detCommands == null || detCommands.isEmpty()) {
            return Mono.error(new IllegalArgumentException("La liste des détails de la facture est vide ou nulle"));}
        return invoicePayload.generateCode()
                .doOnNext(invoiceCode -> log.info("[CREATE] invoiceCode généré = {}", invoiceCode))
                .flatMap(invoiceCode ->
                        Flux.fromIterable(detCommands)
                                // ───────── PHASE 1 : VÉRIFICATIONS (aucune écriture) ─────────
                                .concatMap(detCommand ->
                                        invoiceDetPayload.generateCode()
                                                .doOnNext(detCode -> log.info(
                                                        "[CREATE] detCode généré = {} pour produit {}",
                                                        detCode, detCommand.drugCode()))
                                                .flatMap(detCode ->
                                                        feignPayload.checkStock(new GetByCodeQuery(detCommand.drugCode()))
                                                                .flatMap(resp -> {
                                                                    if (!resp.success()) {
                                                                        return Mono.error(new IllegalStateException(
                                                                                resp.message() != null
                                                                                        ? resp.message()
                                                                                        : "Stock indisponible pour " + detCommand.drugCode()));
                                                                    }
                                                                    return Mono.just(detCode);
                                                                })
                                                )
                                )
                                .collectList()
                                // ← si on arrive ici, TOUTES les vérifs sont OK
                                // ───────── PHASE 2 : ÉCRITURES (tout est validé) ─────────
                                .flatMap(validatedDetCodes ->
                                        Flux.range(0, validatedDetCodes.size())
                                                .concatMap(i -> {
                                                    String detCode = validatedDetCodes.get(i);
                                                    CreateInvoiceDetCommand detCommand = detCommands.get(i);
                                                    InvoiceDet invoiceDet = InvoiceDet.builder()
                                                            .invoiceDetId(UUID.randomUUID().toString())
                                                            .invoiceDetCode(detCode)
                                                            .invoiceCode(invoiceCode)
                                                            .pharmaCode(command.pharmaCode())
                                                            .pharmaName(command.pharmaName())
                                                            .username(command.username())
                                                            .status(STATUS.ENABLE.getCode())
                                                            .recordDate(command.recordDate() != null ? command.recordDate() : LOGCREATED.DATE())
                                                            .price(detCommand.price())
                                                            .qty(detCommand.qty())
                                                            .amount(detCommand.price() * detCommand.qty())
                                                            .logCreatedDate(LOGCREATED.DATE())
                                                            .logCreatedAt(LOGCREATED.AT())
                                                            .logCreatedMonth(LOGCREATED.MONTH())
                                                            .logCreatedYear(LOGCREATED.YEAR())
                                                            .drugName(detCommand.drugName())
                                                            .drugCode(detCommand.drugCode())
                                                            .build();
                                                    return template.insert(invoiceDet);
                                                })
                                                .doOnNext(savedDet -> log.info(
                                                        "[CREATE] InvoiceDet sauvegardé = {} (produit {})",
                                                        savedDet.getInvoiceDetCode(),
                                                        savedDet.getInvoiceDetId()))
                                                .collectList()
                                )
                                .flatMap(savedDets -> {
                                    Invoice invoice = Invoice.builder()
                                            .invoiceId(UUID.randomUUID().toString())
                                            .invoiceCode(invoiceCode)
                                            .pharmaCode(command.pharmaCode())
                                            .pharmaName(command.pharmaName())
                                            .status(STATUS.ENABLE.getCode())
                                            .recordDate(command.recordDate() != null ? command.recordDate() : LOGCREATED.DATE())
                                            .amount(savedDets.stream().mapToDouble(InvoiceDet::getAmount).sum())
                                            .qty((long) savedDets.size())
                                            .username(command.username())
                                            .logCreatedDate(LOGCREATED.DATE())
                                            .logCreatedAt(LOGCREATED.AT())
                                            .logCreatedMonth(LOGCREATED.MONTH())
                                            .logCreatedYear(LOGCREATED.YEAR())
                                            .build();


                                    CrashCreatedCommand crashCreatedCommand = new CrashCreatedCommand(
                                            "Vente"+"-"+ LOGCREATED.AT(),
                                            savedDets.stream().mapToDouble(InvoiceDet::getAmount).sum(),
                                            command.pharmaCode(),
                                            command.pharmaName(),
                                            command.username()
                                    );

                                    return template.insert(invoice)
                                            .doOnNext(saved -> log.info(
                                                    "[CREATE] Invoice sauvegardé = {}", saved.getInvoiceCode()))
                                            .then(feignPayload.createCrash(crashCreatedCommand))
                                            .thenReturn(savedDets);
                                })
                                // décrément stock APRÈS insert, seulement si tout est OK
                                .flatMap(savedDets ->
                                        Flux.fromIterable(savedDets)
                                                .concatMap(savedDet ->
                                                        feignPayload.removeInStock(new UpdateStockCommand(
                                                                command.pharmaCode(),
                                                                savedDet.getDrugCode(),
                                                                savedDet.getQty(),
                                                                command.username()
                                                        )) .flatMap(response -> Boolean.TRUE.equals(response.success())
                                                                ? Mono.just(response)                                    // OK → continue
                                                                : Mono.error(new StockSellException(response.message())))  // ❌ STOCK EMPTY

                                                )
                                                .then(Mono.just(savedDets.get(0)))
                                                .map(savedDet -> {
                                                    InvoiceDetResponse response = new InvoiceDetResponse(
                                                            savedDet.getInvoiceDetId(),
                                                            savedDet.getInvoiceDetCode(),
                                                            savedDet.getInvoiceCode(),
                                                            savedDet.getPharmaCode(),
                                                            savedDet.getPharmaName(),
                                                            savedDet.getDrugCode(),
                                                            savedDet.getDrugName(),
                                                            savedDet.getQty(),
                                                            savedDet.getPrice(),
                                                            savedDet.getAmount(),
                                                            savedDet.getUsername(),
                                                            savedDet.getRecordDate(),
                                                            savedDet.getStatus(),
                                                            savedDet.getLogCreatedAt(),
                                                            savedDet.getLogCreatedDate(),
                                                            savedDet.getLogCreatedMonth(),
                                                            savedDet.getLogCreatedYear()
                                                    );
                                                    return new LookupInvoiceDetResponse(true, response);
                                                })
                                )



                );



    }
    private final InvoiceRepository invoiceRepository;
    private final InvoiceDetRepository invoiceDetRepository;



    @Override
    public Mono<Void> delete() {
        return invoiceDetRepository.deleteAll()
                .then(invoiceRepository.deleteAll());
    }

}
