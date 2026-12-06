package com.smu.league.settings.drug.query.api.handler.impl;

import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.cmd.UpdateStatusCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.feign.exception.ResourceNotFoundException;
import com.smu.league.settings.drug.cmd.api.command.DrugCreatedCommand;
import com.smu.league.settings.drug.cmd.api.command.DrugUpdatedCommand;
import com.smu.league.settings.drug.core.payload.DrugPayload;
import com.smu.league.settings.drug.core.model.Drug;
import com.smu.league.settings.drug.query.api.handler.DrugEventHandler;
import com.smu.league.settings.drug.query.api.repository.DrugRepository;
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
public class DrugEventHandlerImpl implements DrugEventHandler {
    private final DrugRepository drugRepository;
    private final DrugPayload drugPayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;

    @Override
    public Mono<ResponseEntity<Void>> create(DrugCreatedCommand command) {
        return drugPayload.getCode().flatMap(code -> {
            Drug drug = Drug.builder().drugId(UUID.randomUUID().toString())
                    .drugCode(code).drugName(command.drugName())
                    .shelfCode(command.shelfCode())
                    .shelfName(command.shelfName())
                    .genericName(command.genericName()).grpMedicine(command.grpMedicine()).status(STATUS.ENABLE.getCode()).logCreatedAt(LOGCREATED.AT()).logCreatedDate(LOGCREATED.DATE()).logCreatedMonth(LOGCREATED.MONTH()).logCreatedYear(LOGCREATED.YEAR()).build();

            return template.insert(drug);
        }).doOnNext(saved -> log.info("Drug created: {}", saved.getDrugId())).thenReturn(ResponseEntity.ok().build());
    }

    @Override
    public Mono<Drug> update(DrugUpdatedCommand command) {
        return drugRepository.findByDrugCode(command.code()).flatMap(drug -> {
            String oldValue = drug.getDrugName();
            drug.setDrugName(command.drugName());
            drug.setShelfCode(command.shelfCode());
            drug.setShelfName(command.shelfName());
            drug.setGenericName(command.genericName());
            drug.setGrpMedicine(command.grpMedicine());
            return drugRepository.save(drug)
                    .flatMap(savedDrug -> {
                        CreateOperationCommand operationCommand = new CreateOperationCommand(
                                OPERATION_NAMES.UPDATE_DRUG.getCode(),
                                oldValue,
                                savedDrug.getDrugName(),
                                LOGCREATED.DATE(),
                                "",
                                "",
                                ""
                        );
                        return feignPayload.createOperation(operationCommand).thenReturn(savedDrug);
                    });
        });
    }


    @Override
    public Mono<Drug> enable(UpdateStatusCommand command) {
        return drugRepository.findByDrugCode(command.code()).switchIfEmpty(Mono.error(new ResourceNotFoundException("Product", "code", command.code()))).flatMap(existing -> {
            String oldStatus = existing.getStatus();
            existing.setStatus(STATUS.ENABLE.getCode());
            return drugRepository.save(existing).flatMap(saved -> {
                CreateOperationCommand operation = new CreateOperationCommand(
                        OPERATION_NAMES.ENABLE_DRUG.getCode(),
                        oldStatus,
                        saved.getStatus(),
                        LOGCREATED.DATE(),
                        "",
                        "",
                        ""
                );
                return feignPayload.createOperation(operation).thenReturn(saved);
            });
        }).doOnError(err -> log.error("Error updating drug: {}", err.getMessage()));
    }


    @Override
    public Mono<Drug> disable(UpdateStatusCommand command) {
        return drugRepository.findByDrugCode(command.code()).switchIfEmpty(Mono.error(new ResourceNotFoundException("Product", "code", command.code()))).flatMap(existing -> {
            String oldStatus = existing.getStatus();
            existing.setStatus(STATUS.DISABLE.getCode());
            return drugRepository.save(existing).flatMap(saved -> {
                CreateOperationCommand operation = new CreateOperationCommand(
                        OPERATION_NAMES.DISABLE_DRUG.getCode(),
                        oldStatus,
                        saved.getStatus(),
                        LOGCREATED.DATE(),
                        "",
                        "",
                        ""
                );
                return feignPayload.createOperation(operation).thenReturn(saved);
            });
        }).doOnError(err -> log.error("Error updating drug: {}", err.getMessage()));
    }


}
