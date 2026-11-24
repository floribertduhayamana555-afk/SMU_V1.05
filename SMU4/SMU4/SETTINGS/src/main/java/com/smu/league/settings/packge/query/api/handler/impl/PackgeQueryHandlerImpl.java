package com.smu.league.settings.packge.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.packge.core.model.Packge;
import com.smu.league.settings.packge.query.api.handler.PackgeQueryHandler;
import com.smu.league.settings.packge.query.api.repository.PackgeRepository;
import com.smu.league.settings.packge.query.api.response.PackgeResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class PackgeQueryHandlerImpl implements PackgeQueryHandler {
    private final PackgeRepository packageRepository;

    @Override
    public Flux<PackgeResponse> findAll() {
        return packageRepository.findAll()
                .flatMap(pkg -> Mono.just(getPackge(pkg)));
    }

    @Override
    public Mono<PackgeResponse> findByCode(GetByCodeQuery query) {
        return packageRepository.findByPackageCode(query.code())
                .flatMap(pkg -> Mono.just(getPackge(pkg)));
    }

    private PackgeResponse getPackge(Packge pkg) {
        return new PackgeResponse(
                pkg.getPackageId(),
                pkg.getPackageCode(),
                pkg.getPackageName()
        );
    }
}
