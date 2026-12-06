package com.smu.league.settings.supplier.query.api.handler.impl;

import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.settings.supplier.cmd.api.command.SupplierCreatedCommand;
import com.smu.league.settings.supplier.cmd.api.command.SupplierUpdatedCommand;
import com.smu.league.settings.supplier.core.model.Supplier;
import com.smu.league.settings.supplier.core.payload.SupplierPayload;
import com.smu.league.settings.supplier.query.api.handler.SupplierEventHandler;
import com.smu.league.settings.supplier.query.api.repository.SupplierRepository;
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
public class SupplierEventHandlerImpl implements SupplierEventHandler {
    private final SupplierRepository supplierRepository;
    private final SupplierPayload supplierPayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;

    @Override
    public Mono<ResponseEntity<Void>> create(SupplierCreatedCommand command) {
        return supplierPayload.getCode()
                .flatMap(code -> {
                    Supplier supplier = Supplier.builder()
                            .supplierId(UUID.randomUUID().toString())
                            .supplierCode(code)
                            .supplierName(command.supplierName())
                            .nickname(command.nickname())
                            .phoneNo(command.phoneNo())
                            .nif(command.nif())
                            .rc(command.rc())
                            .address(command.address())
                            .routeNo(command.routeNo())
                            .houseNo(command.houseNo())
                            .status(STATUS.ENABLE.getCode())
                            .logCreatedAt(LOGCREATED.AT())
                            .logCreatedDate(LOGCREATED.DATE())
                            .logCreatedMonth(LOGCREATED.MONTH())
                            .logCreatedYear(LOGCREATED.YEAR())
                            .build();

                    return template.insert(supplier);
                })
                .doOnNext(saved -> log.info("Supplier created: {}", saved.getSupplierId()))
                .thenReturn(ResponseEntity.ok().build());
    }

    @Override
    public Mono<Supplier> update(SupplierUpdatedCommand command) {
        return supplierRepository.findBySupplierCode(command.code())
                .flatMap(supplier -> {
                    String oldValue = supplier.getSupplierName();
                    supplier.setSupplierName(command.supplierName());
                    supplier.setNickname(command.nickname());
                    supplier.setPhoneNo(command.phoneNo());
                    supplier.setNif(command.nif());
                    supplier.setRc(command.rc());
                    supplier.setAddress(command.address());
                    supplier.setRouteNo(command.routeNo());
                    supplier.setHouseNo(command.houseNo());
                    return supplierRepository.save(supplier)
                            .flatMap(savedSupplier -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.UPDATE_SUPPLIER.getCode(),
                                        oldValue,
                                        savedSupplier.getSupplierName(),
                                        LOGCREATED.DATE(),
                                        "",
                                        "",
                                        ""
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedSupplier);
                            });
                });
    }
}
