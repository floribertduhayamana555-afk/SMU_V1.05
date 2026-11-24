package com.smu.league.purchase.purchaseinvoice.cmd.api.controller;//package com.smu.league.manufacture.purchaseinvoice.cmd.api.controller;
//
//import com.smu.league.feign.dto.MessageResponse;
//import com.smu.league.purchase.core.utils.MSGRESP;
//import com.smu.league.purchase.purchaseinvoice.cmd.api.command.CreatePurchaseInvoiceCommand;
//import com.smu.league.purchase.purchaseinvoice.cmd.api.command.DeletePurchaseInvoiceCommand;
//import com.smu.league.purchase.purchaseinvoice.cmd.api.command.UpdatePurchaseInvoiceCommand;
//import com.smu.league.purchase.purchaseinvoice.cmd.api.handler.PurchaseInvoiceEventHandler;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import reactor.core.publisher.Mono;
//
//@RestController
//@RequiredArgsConstructor
//@RequestMapping(path = "api/v1/smu/league/purchase/purchaseinvoice")
//@Tag(name = "PurchaseInvoice", description = "PurchaseInvoice Command Endpoints")
//public class PurchaseInvoiceCommandController {
//
//    private final PurchaseInvoiceEventHandler handler;
//
//    @Operation(summary = "Create PurchaseInvoice ")
//    @PostMapping(path = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
//    public Mono<ResponseEntity<MessageResponse>> create(@Valid @RequestBody CreatePurchaseInvoiceCommand command) {
//        return handler.create(command)
//                .map(e -> ResponseEntity.status(HttpStatus.CREATED)
//                        .body(new MessageResponse(true, MSGRESP.CREATED)))
//                .defaultIfEmpty(ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                        .body(new MessageResponse(false, MSGRESP.FAILED)));
//    }
//
//    @Operation(summary = "Update PurchaseInvoice")
//    @PutMapping(path = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
//    public Mono<ResponseEntity<MessageResponse>> update(@Valid @RequestBody UpdatePurchaseInvoiceCommand command) {
//        return handler.update(command)
//                .map(e -> ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)))
//                .defaultIfEmpty(ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                        .body(new MessageResponse(false, MSGRESP.FAILED)));
//    }
//
//
//}
