package com.smu.league.purchase.purchaseinvoicedet.cmd.api.controller;


import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.purchase.purchaseinvoicedet.query.api.handler.PurchaseDetEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/purchase/delete-purchases")
@Tag(name = "PurchaseDet", description = "PurchaseDet Command Endpoints")
public class DeletePurchaseAndDetController {
    private final PurchaseDetEventHandler handler;
    @Operation(summary = "Delete all PurchaseDet and Purchase")
    @DeleteMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<MessageResponse>> delete() {
        return handler.delete()
                .thenReturn(ResponseEntity.ok(new MessageResponse(true, MSGRESP.DELETED)))
                .onErrorResume(e -> Mono.just(
                        ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new MessageResponse(false, MSGRESP.FAILED))
                ));
    }
}
