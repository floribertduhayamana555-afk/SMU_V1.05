package com.smu.league.controls.control.query.api.handler.impl;

import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.controls.control.cmd.api.command.ControlCreatedCommand;
import com.smu.league.controls.control.cmd.api.command.ControlUpdatedCommand;
import com.smu.league.controls.control.core.model.Control;
import com.smu.league.controls.control.core.payload.ControlPayload;
import com.smu.league.controls.control.query.api.handler.ControlEventHandler;
import com.smu.league.controls.control.query.api.repository.ControlRepository;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ControlEventHandlerImpl implements ControlEventHandler {
    private final ControlRepository controlRepository;
    private final ControlPayload controlPayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;
    @Override
    public Mono<ResponseEntity<Void>> create(ControlCreatedCommand command) {
        return controlPayload.getCode()
                .flatMap(code -> {
                    Control control = Control.builder()
                            .controlId(UUID.randomUUID().toString())
                            .controlCode(code)
                            .controlName(command.controlName())
                            .controlType(command.controlType())
                            .controlStatus( command.controlStatus())
                            .periodMonth(command.periodMonth())
                            .periodYear(command.periodYear())
                            .periodStart(command.periodStart())
                            .periodEnd(command.periodEnd())
                            // Référentiels
                            .pharmacyCode(command.pharmacyCode())
                            .pharmacyName(command.pharmacyName())
                            .departmentCode(command.departmentCode())
                            .departmentName(command.departmentName())
                            .userCode(command.userCode())
                            .userName(command.userName())
                            // Achats
                            .totalPurchaseAmount(command.totalPurchaseAmount())
                            .totalPurchaseCount(command.totalPurchaseCount())
                            .totalPurchasePaid(command.totalPurchasePaid())
                            .totalPurchaseDue(command.totalPurchaseDue())
                            // Ventes
                            .totalSaleAmount(command.totalSaleAmount())
                            .totalSaleCount(command.totalSaleCount())
                            .totalSalePaid(command.totalSalePaid())
                            .totalSaleDue(command.totalSaleDue())                            // Stock
                            .totalStockValue(command.totalStockValue())
                            .totalStockQuantity(command.totalStockQuantity())
                            .stockAlertCount(command.stockAlertCount())
                            .expiredDrugCount(command.expiredDrugCount())
                            .nearExpiryDrugCount(command.nearExpiryDrugCount())
                            // Finances
                            .totalExpenseAmount(command.totalExpenseAmount())
                            .totalDepositAmount(command.totalDepositAmount())
                            .totalWithdrawAmount(command.totalWithdrawAmount())
                            .cashBalance(command.cashBalance())
                            .bankBalance(command.bankBalance())
                            // Résultats
                            .grossMargin(command.grossMargin())
                            .netResult(command.netResult())
                            .lossAmount(command.lossAmount())
                            .incidentCount(command.incidentCount())
                            .crashCount(command.crashCount())
                            // Audit
                            .controlDate( command.controlDate())
                            .validatedBy(command.validatedBy())
                            .validatedAt(command.validatedAt())
                            .observation(command.observation())
                            .status(STATUS.ENABLE.getCode())
                            .logCreatedAt(LOGCREATED.AT())
                            .logCreatedDate(LOGCREATED.DATE())
                            .logCreatedMonth(LOGCREATED.MONTH())
                            .logCreatedYear(LOGCREATED.YEAR())
                            .build();

                    return template.insert(control);
                })
                .doOnNext(saved -> log.info("Control created: {}", saved.getControlId()))
                .thenReturn(ResponseEntity.ok().build());
    }


    @Override
    public Mono<Control> update(ControlUpdatedCommand command) {
        return controlRepository.findByControlCode(command.code())
                .flatMap(control -> {
                    String oldValue = control.getControlName();
                    control.setControlName(command.controlName());
                    return controlRepository.save(control)
                            .flatMap(savedControl -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.UPDATE_CONTROL.getCode(),
                                        oldValue,
                                        savedControl.getControlName(),
                                        LOGCREATED.DATE(),
                                        savedControl.getPharmacyCode(),
                                        savedControl.getPharmacyName(),
                                        savedControl.getUserName()
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedControl);
                            });
                });
    }
}
