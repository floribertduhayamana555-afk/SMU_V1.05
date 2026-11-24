package com.smu.league.settings.family.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.family.core.model.Family;
import com.smu.league.settings.family.query.api.handler.FamilyQueryHandler;
import com.smu.league.settings.family.query.api.repository.FamilyRepository;
import com.smu.league.settings.family.query.api.response.FamilyResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class FamilyQueryHandlerImpl implements FamilyQueryHandler {
    private final FamilyRepository familyRepository;

    @Override
    public Flux<FamilyResponse> findAll() {
        return familyRepository.findAll()
                .flatMap(family -> Mono.just(getFamily(family)));
    }

    @Override
    public Mono<FamilyResponse> findByCode(GetByCodeQuery query) {
        return familyRepository.findByFamilyCode(query.code())
                .flatMap(family -> Mono.just(getFamily(family)));
    }

    private FamilyResponse getFamily(Family family) {
        return new FamilyResponse(
                family.getFamilyId(),
                family.getFamilyCode(),
                family.getFamilyName()
        );
    }
}
