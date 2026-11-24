//package com.smu.league.invoicedet.cmd.api.controller;
//
//import com.smu.league.feign.core.dto.MessageResponse;
//import com.smu.league.feign.core.utils.MSGRESP;
//import com.smu.league.invoicedet.query.api.handler.InvoiceDetEventHandler;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.DeleteMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import reactor.core.publisher.Mono;
//
//@RestController
//@RequiredArgsConstructor
//@RequestMapping(path = "api/v1/smu/league/invoices/invoicecmdtdet/delete-invoicecmdtdet")
//@Tag(name = "InvoiceCommandDet", description = "InvoiceCommandDet Command Endpoints")
//public class DeleteInvoiceCmdDetController {
//
//    private final InvoiceDetEventHandler handler;
//
//    @Operation(summary = "Delete/Annuler InvoiceCommandDet")
//    @DeleteMapping(produces = MediaType.APPLICATION_JSON_VALUE)
//    public Mono<ResponseEntity<MessageResponse>> delete(@Valid @RequestBody DeleteInvoiceDetCommand command) {
//        return handler.delete(command)
//                .then(Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.DELETED))))
//                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
//                        .body(new MessageResponse(false, e.getMessage()))));
//    }
//
//}
