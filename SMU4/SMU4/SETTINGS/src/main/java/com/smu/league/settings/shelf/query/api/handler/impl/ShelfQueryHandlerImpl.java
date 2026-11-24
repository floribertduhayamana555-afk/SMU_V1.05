package com.smu.league.settings.shelf.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.shelf.core.model.Shelf;
import com.smu.league.settings.shelf.query.api.handler.ShelfQueryHandler;
import com.smu.league.settings.shelf.query.api.repository.ShelfRepository;
import com.smu.league.settings.shelf.query.api.response.ShelfResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class ShelfQueryHandlerImpl implements ShelfQueryHandler {
    private final ShelfRepository shelfRepository;

    @Override
    public Flux<ShelfResponse> findAll() {
        return shelfRepository.findAll()
                .flatMap(shelf -> Mono.just(getShelf(shelf)));
    }

    @Override
    public Mono<ShelfResponse> findByCode(GetByCodeQuery query) {
        return shelfRepository.findByShelfCode(query.code())
                .flatMap(shelf -> Mono.just(getShelf(shelf)));
    }

    private ShelfResponse getShelf(Shelf shelf) {
        return new ShelfResponse(
                shelf.getShelfId(),
                shelf.getShelfCode(),
                shelf.getShelfName()
        );
    }
}
