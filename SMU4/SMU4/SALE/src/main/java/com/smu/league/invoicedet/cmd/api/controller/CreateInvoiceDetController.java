package com.smu.league.invoicedet.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.feign.exception.response.StockSellException;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.invoice.cmd.api.command.CreateInvoiceCommand;
import com.smu.league.invoicedet.query.api.handler.InvoiceDetEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping(path = "api/v1/smu/league/invoices/invoice-det/create-invoice")
@Tag(name = "InvoiceDet", description = "InvoiceDet Endpoints")
public class CreateInvoiceDetController {
    private final FeignPayload feignPayload;

    private final InvoiceDetEventHandler invoiceDetEventHandler;

    @Operation(summary = "Create InvoiceDet")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<MessageResponse>> create(@Valid @RequestBody CreateInvoiceCommand command) {
        return invoiceDetEventHandler.create(command)
                .map(res -> ResponseEntity.ok(new MessageResponse(true, MSGRESP.CREATED)))
                .onErrorResume(StockSellException.class, e -> Mono.just(
                        ResponseEntity.status(HttpStatus.CONFLICT)   // 409 = stock insuffisant
                                .body(new MessageResponse(false, e.getMessage()))))
                .onErrorResume(e -> {
                    log.error("Error to create invoice: {}", e.getMessage(), e);
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(new MessageResponse(false, e.getMessage())));
                });
    }
//    public Mono<ResponseEntity<MessageResponse>> create(@Valid @RequestBody CreateInvoiceCommand command) {
//        return feignPayload.verifyPharmacyCode(new GetByCodeQuery(command.pharmaCode()))
//                .flatMap(lookupPharmacyResponse -> {
//            if (!lookupPharmacyResponse.success()) {
//                return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse(false,MSGRESP.NOT_FOUND)));
//            }
//        return invoiceDetEventHandler.create(command)
//                .map(savedDet -> ResponseEntity.status(HttpStatus.CREATED)
//                        .body(new MessageResponse(true, MSGRESP.CREATED)))
//                .onErrorResume(e -> {
//                    log.error("Error to create invoice: {}", e.getMessage());
//                    return Mono.just(ResponseEntity.badRequest()
//                            .body(new MessageResponse(false, e.getMessage())));
//                });
//        });
//    }
}