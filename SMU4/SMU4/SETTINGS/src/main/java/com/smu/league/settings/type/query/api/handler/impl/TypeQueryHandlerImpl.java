package com.smu.league.settings.type.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.type.core.model.Type;
import com.smu.league.settings.type.query.api.handler.TypeQueryHandler;
import com.smu.league.settings.type.query.api.repository.TypeRepository;
import com.smu.league.settings.type.query.api.response.TypeResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class TypeQueryHandlerImpl implements TypeQueryHandler {
    private final TypeRepository typeRepository;

    @Override
    public Flux<TypeResponse> findAll() {
        return typeRepository.findAll()
                .flatMap(type -> Mono.just(getType(type)));
    }

    @Override
    public Mono<TypeResponse> findByCode(GetByCodeQuery query) {
        return typeRepository.findByTypeCode(query.code())
                .flatMap(type -> Mono.just(getType(type)));
    }

    private TypeResponse getType(Type type) {
        return new TypeResponse(
                type.getTypeId(),
                type.getTypeCode(),
                type.getTypeName()
        );
    }
}
