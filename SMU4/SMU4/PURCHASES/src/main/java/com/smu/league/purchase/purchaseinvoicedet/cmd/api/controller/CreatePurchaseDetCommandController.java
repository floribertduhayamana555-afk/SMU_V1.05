package com.smu.league.purchase.purchaseinvoicedet.cmd.api.controller;

import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.core.payload.FeignPayload;

import com.smu.league.feign.core.utils.MSGRESP;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.purchase.purchaseinvoice.cmd.api.command.CreatePurchaseCommand;
import com.smu.league.purchase.purchaseinvoicedet.cmd.api.command.CreatePurchaseDetCommand;
import com.smu.league.purchase.purchaseinvoicedet.query.api.handler.PurchaseDetEventHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/v1/smu/league/purchase/create-purchasedet")
@Tag(name = "PurchaseDet", description = "PurchaseDet Command Endpoints")
public class CreatePurchaseDetCommandController {
    private final PurchaseDetEventHandler handler;
    private final FeignPayload feignPayload;

    @Operation(summary = "Create PurchaseDet ")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<MessageResponse>> create(@Valid @RequestBody CreatePurchaseCommand command) {
        return feignPayload.verifyPharmacyCode(new GetByCodeQuery(command.pharmaCode())).flatMap(messageResponse -> {
            if (!messageResponse.success()) {
                return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse(false, MSGRESP.NOT_FOUND)));
            }
            List<CreatePurchaseDetCommand> detCommands = command.createPurchaseDetCommands();
            return Flux.fromIterable(detCommands).flatMap(det -> feignPayload.verifyDrugCode(
                    new GetByCodeQuery(det.productCode()))).collectList()

                    .flatMap(responses -> {
                        boolean allValid = responses.stream().allMatch(MessageResponse::success);
                        if (!allValid) {
                            MessageResponse firstFailed = responses.stream()
                                    .filter(r -> !r.success()).findFirst().orElse(new MessageResponse(false, "Raw material not found"));
                            return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                    .body(new MessageResponse(false, firstFailed.message())));
                        }


                        return handler.create(command).map(e -> ResponseEntity.status(HttpStatus.CREATED)
                                .body(new MessageResponse(true, MSGRESP.CREATED)))
                                .defaultIfEmpty(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                        .body(new MessageResponse(false, MSGRESP.FAILED)));
                    });
        });
    }
}
