package com.smu.league.settings.stockchechedbook.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.settings.stockchechedbook.cmd.api.command.StockChechedBookUpdatedCommand;
import com.smu.league.settings.stockchechedbook.core.payload.StockChechedBookPayload;
import com.smu.league.settings.stockchechedbook.query.api.handler.StockChechedBookEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@RestController
@RequestMapping(path = "api/v1/smu/league/stocks/stockchechedbook/update")
@Tag(name = "StockChechedBook", description = "Data REST API for stockchechedbook resource")
public class UpdateStockChechedBookController {
    private final StockChechedBookEventHandler stockChechedBookEventHandler;
    private final StockChechedBookPayload stockChechedBookPayload;

    @Operation(summary = "Update a stockchechedbook")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> update(@Valid @RequestBody StockChechedBookUpdatedCommand command) {
        return stockChechedBookPayload.updateException(command).flatMap(exists -> {
            if (Boolean.TRUE.equals(exists)) return Mono.just(ResponseEntity.badRequest()
                    .body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
            else return stockChechedBookEventHandler.update(command).flatMap(stockChechedBook -> {
                if (stockChechedBook != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
