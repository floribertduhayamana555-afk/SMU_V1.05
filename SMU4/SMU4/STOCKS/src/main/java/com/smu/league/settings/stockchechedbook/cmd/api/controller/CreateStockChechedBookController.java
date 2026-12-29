package com.smu.league.settings.stockchechedbook.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.settings.stockchechedbook.cmd.api.command.StockChechedBookCreatedCommand;
import com.smu.league.settings.stockchechedbook.core.payload.StockChechedBookPayload;
import com.smu.league.settings.stockchechedbook.query.api.handler.StockChechedBookEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/stocks/stockchechedbook/create")
@Tag(name = "StockChechedBook", description = "Data REST API for stockchechedbook resource")
public class CreateStockChechedBookController {
    private final StockChechedBookPayload stockChechedBookPayload;
    private final StockChechedBookEventHandler stockChechedBookEventHandler;

    @Operation(summary = "Create stockchechedbook")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<?>> create(@Valid @RequestBody StockChechedBookCreatedCommand command) {
        return stockChechedBookPayload.createException(command).flatMap(exists -> {
            if (exists) return Mono.just(ResponseEntity.badRequest().body(new MessageResponse(false, MSGRESP.CHECKING_EXIST)));
            else
                return stockChechedBookEventHandler.create(command).flatMap(stockChechedBook -> {
                if (stockChechedBook != null)
                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.CREATED)));
                else return Mono.just(ResponseEntity.badRequest()
                        .body(new MessageResponse(false, MSGRESP.FAILED)));
            });
        });
    }
}
