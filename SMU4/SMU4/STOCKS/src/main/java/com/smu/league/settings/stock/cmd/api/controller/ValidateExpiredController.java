package com.smu.league.settings.stock.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.feign.cmd.*;
import com.smu.league.settings.stock.cmd.api.command.UpdateStockByShelfCommand;
import com.smu.league.settings.stock.cmd.api.command.UpdateStockCommand;
import com.smu.league.settings.stock.query.api.handler.StockEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/stocks/stock/validate-expired")
@Tag(name = "Stock", description = "Stock Command Endpoints")
public class ValidateExpiredController {

    private final StockEventHandler stockEventHandler;

    @Operation(summary = "Update Stock")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<MessageResponse>> update(@Valid @RequestBody UpdateStockByShelfCommand command) {
        return stockEventHandler.validateExpired(command)
                .then(Mono.just(ResponseEntity.ok(
                        new MessageResponse(true, MSGRESP.UPDATED))))
                .onErrorResume(err -> {
                    // ✅ Log l'erreur pour diagnostiquer
                    log.error("Error validating expired stock: {}", err.getMessage(), err);
                    return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(new MessageResponse(false, err.getMessage())));
                });
    }
}
