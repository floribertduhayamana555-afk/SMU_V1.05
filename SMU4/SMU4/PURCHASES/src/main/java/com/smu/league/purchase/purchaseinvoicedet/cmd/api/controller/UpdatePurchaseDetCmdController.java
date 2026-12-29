package com.smu.league.purchase.purchaseinvoicedet.cmd.api.controller;


import com.smu.league.feign.cmd.UpdateStatusCommand;
import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.purchase.purchaseinvoicedet.cmd.api.command.UpdatePurchaseDetCommand;
import com.smu.league.purchase.purchaseinvoicedet.query.api.handler.PurchaseDetEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/purchase/update-purchase-invoice-det")
@Tag(name = "PurchaseDet", description = "PurchaseDet Command Endpoints")
public class UpdatePurchaseDetCmdController {
    private final PurchaseDetEventHandler handler;
    @Operation(summary = "Update PurchaseDet")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<MessageResponse>> update(@Valid @RequestBody UpdatePurchaseDetCommand command) {
        return handler.update(command).map(e -> ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)))
                .defaultIfEmpty(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse(false, MSGRESP.FAILED)));
    }
}
