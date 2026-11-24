package com.smu.league.settings.drug.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.drug.core.model.Drug;
import com.smu.league.settings.drug.query.api.handler.DrugQueryHandler;
import com.smu.league.settings.drug.query.api.repository.DrugRepository;
import com.smu.league.settings.drug.query.api.response.DrugResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class DrugQueryHandlerImpl implements DrugQueryHandler {
    private final DrugRepository drugRepository;

    @Override
    public Flux<DrugResponse> findAll() {
        return drugRepository.findAll()
                .flatMap(drug -> Mono.just(getDrug(drug)));
    }

    @Override
    public Mono<DrugResponse> findByCode(GetByCodeQuery query) {
        return drugRepository.findByDrugCode(query.code())
                .flatMap(drug -> Mono.just(getDrug(drug)));
    }

    private DrugResponse getDrug(Drug drug) {
        return new DrugResponse(
                drug.getDrugId(),
                drug.getDrugCode(),
                drug.getDrugName(),
                drug.getShelfCode(),
                drug.getShelfName(),
                drug.getGenericName(),
                drug.getGrpMedicine(),
                drug.getStatus(),
                drug.getLogCreatedAt(),
                drug.getLogCreatedDate(),
                drug.getLogCreatedMonth(),
                drug.getLogCreatedYear()
        );
    }
}
