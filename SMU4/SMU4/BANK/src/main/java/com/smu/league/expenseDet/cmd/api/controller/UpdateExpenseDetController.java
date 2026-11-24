//package com.smu.league.expenseDet.cmd.api.controller;
//
//import com.smu.league.feign.core.dto.MessageResponse;
//import com.smu.league.feign.core.utils.MSGRESP;
//import com.smu.league.expenseDet.cmd.api.command.ExpenseDetUpdatedCommand;
//import com.smu.league.expenseDet.core.payload.ExpenseDetPayload;
//import com.smu.league.expenseDet.query.api.handler.ExpenseDetEventHandler;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PutMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import reactor.core.publisher.Mono;
//
//@RequiredArgsConstructor
//@RestController
//@RequestMapping(path = "api/v1/smu/league/banks/expenseDet/update")
//@Tag(name = "Expense", description = "Data REST API for expenseDet resource")
//public class UpdateExpenseDetController {
//    private final ExpenseDetEventHandler expenseDetEventHandler;
//    private final ExpenseDetPayload expenseDetPayload;
//
//    @Operation(summary = "Update an expenseDet")
//    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE)
//    public Mono<ResponseEntity<?>> update(@Valid @RequestBody ExpenseDetUpdatedCommand command) {
//        return expenseDetPayload.updateException(command).flatMap(exists -> {
//            if (Boolean.TRUE.equals(exists)) return Mono.just(ResponseEntity.badRequest()
//                    .body(new MessageResponse(false, MSGRESP.NAME_EXIST)));
//            else return expenseDetEventHandler.update(command).flatMap(expenseDet -> {
//                if (expenseDet != null)
//                    return Mono.just(ResponseEntity.ok(new MessageResponse(true, MSGRESP.UPDATED)));
//                else return Mono.just(ResponseEntity.badRequest()
//                        .body(new MessageResponse(false, MSGRESP.FAILED)));
//            });
//        });
//    }
//}
