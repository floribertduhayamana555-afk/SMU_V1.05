package com.smu.league.settings.pharmacy.query.api.handler.impl;

import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.settings.pharmacy.core.model.Pharmacy;
import com.smu.league.settings.pharmacy.query.api.handler.PharmacyQueryHandler;
import com.smu.league.settings.pharmacy.query.api.repository.PharmacyRepository;
import com.smu.league.feign.query.response.PharmacyResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class PharmacyQueryHandlerImpl implements PharmacyQueryHandler {
    private final PharmacyRepository pharmacyRepository;

    @Override
    public Flux<PharmacyResponse> findAll() {
        return pharmacyRepository.findAll()
                .flatMap(pharmacy -> Mono.just(getPharmacy(pharmacy)));
    }

    @Override
    public Mono<PharmacyResponse> findByCode(GetByCodeQuery query) {
        return pharmacyRepository.findByPharmacyCode(query.code())
                .flatMap(pharmacy -> Mono.just(getPharmacy(pharmacy)));
    }

    private PharmacyResponse getPharmacy(Pharmacy pharmacy) {
        return new PharmacyResponse(
                pharmacy.getPharmacyId(),
                pharmacy.getPharmacyCode(),
                pharmacy.getPharmacyName(),
                pharmacy.getNickname(),
                pharmacy.getOwnerCode(),
                pharmacy.getOwnerFullname(),
                pharmacy.getProvince(),
                pharmacy.getCommune(),
                pharmacy.getZone(),
                pharmacy.getQuarter(),
                pharmacy.getLongitude(),
                pharmacy.getLatitude(),
                pharmacy.getRayon(),
                pharmacy.getAddressName(),
                pharmacy.getRouteNo(),
                pharmacy.getHouseNo(),
                pharmacy.getPhoneNo(),
                pharmacy.getNif(),
                pharmacy.getRc(),
                pharmacy.getStatus(),
                pharmacy.getLogCreatedAt(),
                pharmacy.getLogCreatedMonth(),
                pharmacy.getLogCreatedYear(),
                pharmacy.getLogCreatedDate()
        );
    }
}
