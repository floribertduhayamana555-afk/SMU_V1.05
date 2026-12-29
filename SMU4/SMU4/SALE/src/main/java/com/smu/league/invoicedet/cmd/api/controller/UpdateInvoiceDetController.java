package com.smu.league.invoicedet.cmd.api.controller;

import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.feign.exception.response.StockSellException;
import com.smu.league.invoicedet.cmd.api.command.UpdateInvoiceDetCommand;
import com.smu.league.invoicedet.core.model.InvoiceDet;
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

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping(path = "api/v1/smu/league/invoices/invoice-det/update-invoice-det")
@Tag(name = "InvoiceDet", description = "InvoiceDet Endpoints")
public class UpdateInvoiceDetController {
    private final FeignPayload feignPayload;

    private final InvoiceDetEventHandler invoiceDetEventHandler;

    @Operation(summary = "Update InvoiceDet")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<InvoiceDet>> update(@Valid @RequestBody UpdateInvoiceDetCommand command) {
        return invoiceDetEventHandler.update(command)
                .map(res -> ResponseEntity.ok(res))
                .onErrorResume(StockSellException.class, e -> {
                    log.error("Stock error: {}", e.getMessage());
                    return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT).body(null));
                })
                .onErrorResume(e -> {
                    log.error("Error to update invoice det: {}", e.getMessage(), e);
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null));
                });
    }
}