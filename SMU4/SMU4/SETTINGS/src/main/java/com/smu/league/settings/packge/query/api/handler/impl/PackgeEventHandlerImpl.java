package com.smu.league.settings.packge.query.api.handler.impl;

import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.settings.packge.cmd.api.command.PackgeCreatedCommand;
import com.smu.league.settings.packge.cmd.api.command.PackgeUpdatedCommand;
import com.smu.league.settings.packge.core.model.Packge;
import com.smu.league.settings.packge.core.payload.PackgePayload;
import com.smu.league.settings.packge.query.api.handler.PackgeEventHandler;
import com.smu.league.settings.packge.query.api.repository.PackgeRepository;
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
public class PackgeEventHandlerImpl implements PackgeEventHandler {
    private final PackgeRepository packageRepository;
    private final PackgePayload packagePayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;

    @Override
    public Mono<ResponseEntity<Void>> create(PackgeCreatedCommand command) {
        return packagePayload.getCode()
                .flatMap(code -> {
                    Packge pkg = Packge.builder()
                            .packageId(UUID.randomUUID().toString())
                            .packageCode(code)
                            .packageName(command.packageName())
                            .build();

                    return template.insert(pkg);
                })
                .doOnNext(saved -> log.info("Packge created: {}", saved.getPackageId()))
                .thenReturn(ResponseEntity.ok().build());
    }

    @Override
    public Mono<Packge> update(PackgeUpdatedCommand command) {
        return packageRepository.findByPackageCode(command.code())
                .flatMap(pkg -> {
                    String oldValue = pkg.getPackageName();
                    pkg.setPackageName(command.packageName());
                    return packageRepository.save(pkg)
                            .flatMap(savedPkg -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.UPDATE_PACKAGE.getCode(),
                                        oldValue,
                                        savedPkg.getPackageName(),
                                        LOGCREATED.DATE(),
                                        "",
                                        "",
                                        ""
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedPkg);
                            });
                });
    }
}
