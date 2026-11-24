package com.smu.league.controls.control.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.controls.control.core.model.Control;
import com.smu.league.controls.control.query.api.handler.ControlQueryHandler;
import com.smu.league.controls.control.query.api.repository.ControlRepository;
import com.smu.league.controls.control.query.api.response.ControlResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class ControlQueryHandlerImpl implements ControlQueryHandler {
    private final ControlRepository controlRepository;

    @Override
    public Flux<ControlResponse> findAll() {
        return controlRepository.findAll()
                .flatMap(control -> Mono.just(getControl(control)));
    }

    @Override
    public Mono<ControlResponse> findByCode(GetByCodeQuery query) {
        return controlRepository.findByControlCode(query.code())
                .flatMap(control -> Mono.just(getControl(control)));
    }

    private ControlResponse getControl(Control control) {
        return new ControlResponse(
                control.getControlId(),
                control.getControlCode(),
                control.getControlName(),
                control.getControlType(),
                control.getControlStatus(),
                control.getPeriodMonth(),
                control.getPeriodYear(),
                control.getPeriodStart(),
                control.getPeriodEnd(),
                control.getPharmacyCode(),
                control.getPharmacyName(),
                control.getDepartmentCode(),
                control.getDepartmentName(),
                control.getUserCode(),
                control.getUserName(),
                control.getTotalPurchaseAmount(),
                control.getTotalPurchaseCount(),
                control.getTotalPurchasePaid(),
                control.getTotalPurchaseDue(),
                control.getTotalSaleAmount(),
                control.getTotalSaleCount(),
                control.getTotalSalePaid(),
                control.getTotalSaleDue(),
                control.getTotalStockValue(),
                control.getTotalStockQuantity(),
                control.getStockAlertCount(),
                control.getExpiredDrugCount(),
                control.getNearExpiryDrugCount(),
                control.getTotalExpenseAmount(),
                control.getTotalDepositAmount(),
                control.getTotalWithdrawAmount(),
                control.getCashBalance(),
                control.getBankBalance(),
                control.getGrossMargin(),
                control.getNetResult(),
                control.getLossAmount(),
                control.getIncidentCount(),
                control.getCrashCount(),
                control.getControlDate(),
                control.getValidatedBy(),
                control.getValidatedAt(),
                control.getObservation(),
                control.getStatus(),
                control.getLogCreatedAt(),
                control.getLogCreatedDate(),
                control.getLogCreatedMonth(),
                control.getLogCreatedYear()
        );
    }
}
