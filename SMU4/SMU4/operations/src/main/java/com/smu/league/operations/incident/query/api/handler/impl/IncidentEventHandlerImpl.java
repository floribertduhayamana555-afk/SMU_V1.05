package com.smu.league.operations.incident.query.api.handler.impl;


import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.feign.exception.ResourceNotFoundException;
import com.smu.league.operations.incident.cmd.api.command.CreateIncidentCommand;
import com.smu.league.operations.incident.cmd.api.command.UpdateIncidentCommand;
import com.smu.league.operations.incident.cmd.api.command.UpdateStatusCommand;
import com.smu.league.operations.incident.core.model.Incident;
import com.smu.league.operations.incident.core.payload.IncidentPayload;
import com.smu.league.operations.incident.query.api.handler.IncidentEventHandler;
import com.smu.league.operations.incident.query.api.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class IncidentEventHandlerImpl implements IncidentEventHandler {

    private final IncidentRepository incidentRepository;
    private final IncidentPayload incidentPayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;

    @Override
    public Mono<Incident> create(CreateIncidentCommand command) {
        return incidentPayload.getCode().flatMap(code -> {
            Incident incident = Incident.builder()
                    .incidentId(UUID.randomUUID().toString()).incidentCode(code).incidentName(command.incidentName())
                    .productCode(command.productCode()).productName(command.productName()).price(command.price()).qty(command.qty())
                    .amount(command.price() * command.qty()).purchaseCode(command.purchaseCode()).recordDate(command.recordDate())
                    .pharmaCode(command.pharmaCode()).pharmaName(command.pharmaName())
                    .username(command.username()).status(STATUS.ENABLE.getCode()).createdDate(LOGCREATED.DATE()).createdAt(LOGCREATED.AT()).createdMonth(LOGCREATED.MONTH()).createdYear(LOGCREATED.YEAR()).build();
            return template.insert(incident).doOnSuccess(saved -> log.info("Incident created: {}", saved.getIncidentCode())).doOnError(err -> log.error("Error creating incident: {}", err.getMessage()));
        });
    }



    @Override
    public Mono<Incident> update(UpdateIncidentCommand command) {
        return incidentRepository.findByIncidentCode(command.incidentCode()).switchIfEmpty(Mono.error(new ResourceNotFoundException("Incident", "code", command.incidentCode()))).flatMap(existing -> {
            String oldValue = existing.getIncidentName();
            existing.setIncidentName(command.incidentName());
            existing.setProductCode(command.productCode());
            existing.setProductName(command.productName());
            existing.setAmount(command.amount());
            existing.setPurchaseCode(command.purchaseCode());
            existing.setRecordDate(command.recordDate());
            existing.setPharmaCode(command.pharmaCode());
            existing.setPharmaName(command.pharmaName());
            existing.setUsername(command.username());
            return incidentRepository.save(existing)
                    .flatMap(savedIncident -> {
                        CreateOperationCommand operationCommand = new CreateOperationCommand(
                                OPERATION_NAMES.UPDATE_INCIDENT.getCode(),
                                oldValue,
                                savedIncident.getIncidentName(),
                                LOGCREATED.DATE(),
                                savedIncident.getPharmaCode(),
                                savedIncident.getPharmaName(),
                                savedIncident.getUsername()
                        );
                        return feignPayload.createOperation(operationCommand).thenReturn(savedIncident);
                    });
        }).doOnSuccess(saved -> log.info("Incident updated: {}", saved.getIncidentCode())).doOnError(err -> log.error("Error updating incident: {}", err.getMessage()));
    }


    @Override
    public Mono<Incident> disable(UpdateStatusCommand command) {
        return incidentRepository.findByIncidentCode(command.code()).switchIfEmpty(Mono.error(new ResourceNotFoundException("Incident", "code", command.code()))).flatMap(existing -> {
            String oldStatus = existing.getStatus();
            existing.setStatus(STATUS.DISABLE.getCode());
            return incidentRepository.save(existing)
                    .flatMap(savedIncident -> {
                        CreateOperationCommand operationCommand = new CreateOperationCommand(
                                OPERATION_NAMES.DISABLE_INCIDENT.getCode(),
                                oldStatus,
                                savedIncident.getStatus(),
                                LOGCREATED.DATE(),
                                savedIncident.getPharmaCode(),
                                savedIncident.getPharmaName(),
                                savedIncident.getUsername()
                        );
                        return feignPayload.createOperation(operationCommand).thenReturn(savedIncident);
                    });
        }).doOnSuccess(saved -> log.info("Incident disabled: {}", saved.getIncidentCode())).doOnError(err -> log.error("Error updating incident: {}", err.getMessage()));
    }

    @Override
    public Mono<Incident> enable(UpdateStatusCommand command) {
        return incidentRepository.findByIncidentCode(command.code()).switchIfEmpty(Mono.error(new ResourceNotFoundException("Incident", "code", command.code()))).flatMap(existing -> {
            String oldStatus = existing.getStatus();
            existing.setStatus(STATUS.ENABLE.getCode());
            return incidentRepository.save(existing)
                    .flatMap(savedIncident -> {
                        CreateOperationCommand operationCommand = new CreateOperationCommand(
                                OPERATION_NAMES.ENABLE_INCIDENT.getCode(),
                                oldStatus,
                                savedIncident.getStatus(),
                                LOGCREATED.DATE(),
                                savedIncident.getPharmaCode(),
                                savedIncident.getPharmaName(),
                                savedIncident.getUsername()
                        );
                        return feignPayload.createOperation(operationCommand).thenReturn(savedIncident);
                    });
        }).doOnSuccess(saved -> log.info("Incident enabled: {}", saved.getIncidentCode())).doOnError(err -> log.error("Error updating incident: {}", err.getMessage()));
    }

}
