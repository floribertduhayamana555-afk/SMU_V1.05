package com.smu.league.settings.shelf.query.api.handler.impl;

import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.settings.shelf.cmd.api.command.ShelfCreatedCommand;
import com.smu.league.settings.shelf.cmd.api.command.ShelfUpdatedCommand;
import com.smu.league.settings.shelf.core.model.Shelf;
import com.smu.league.settings.shelf.core.payload.ShelfPayload;
import com.smu.league.settings.shelf.query.api.handler.ShelfEventHandler;
import com.smu.league.settings.shelf.query.api.repository.ShelfRepository;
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
public class ShelfEventHandlerImpl implements ShelfEventHandler {
    private final ShelfRepository shelfRepository;
    private final ShelfPayload shelfPayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;

    @Override
    public Mono<ResponseEntity<Void>> create(ShelfCreatedCommand command) {
        return shelfPayload.getCode()
                .flatMap(code -> {
                    Shelf shelf = Shelf.builder()
                            .shelfId(UUID.randomUUID().toString())
                            .shelfCode(code)
                            .shelfName(command.shelfName())
                            .build();

                    return template.insert(shelf);
                })
                .doOnNext(saved -> log.info("Shelf created: {}", saved.getShelfId()))
                .thenReturn(ResponseEntity.ok().build());
    }

    @Override
    public Mono<Shelf> update(ShelfUpdatedCommand command) {
        return shelfRepository.findByShelfCode(command.code())
                .flatMap(shelf -> {
                    String oldValue = shelf.getShelfName();
                    shelf.setShelfName(command.shelfName());
                    return shelfRepository.save(shelf)
                            .flatMap(savedShelf -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.UPDATE_SHELF.getCode(),
                                        oldValue,
                                        savedShelf.getShelfName(),
                                        LOGCREATED.DATE(),
                                        "",
                                        "",
                                        ""
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedShelf);
                            });
                });
    }
}
