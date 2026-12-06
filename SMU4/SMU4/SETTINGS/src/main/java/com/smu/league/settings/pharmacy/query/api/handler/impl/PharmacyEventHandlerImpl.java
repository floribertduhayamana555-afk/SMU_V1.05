package com.smu.league.settings.pharmacy.query.api.handler.impl;

import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.core.payload.FeignPayload;

import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyCreatedCommand;
import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyUpdatedAddressCommand;
import com.smu.league.settings.pharmacy.cmd.api.command.PharmacyUpdatedCommand;
import com.smu.league.settings.pharmacy.core.model.Pharmacy;
import com.smu.league.settings.pharmacy.core.payload.PharmacyPayload;
import com.smu.league.settings.pharmacy.query.api.handler.PharmacyEventHandler;
import com.smu.league.settings.pharmacy.query.api.repository.PharmacyRepository;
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
public class PharmacyEventHandlerImpl implements PharmacyEventHandler {
    private final PharmacyRepository pharmacyRepository;
    private final PharmacyPayload pharmacyPayload;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;

    @Override
    public Mono<ResponseEntity<Void>> create(PharmacyCreatedCommand command) {
        return pharmacyPayload.getCode()
                .flatMap(code -> {
                    Pharmacy pharmacy = Pharmacy.builder()
                            .pharmacyId(UUID.randomUUID().toString())
                            .pharmacyCode(code)
                            .pharmacyName(command.pharmacyName())
                            .nickname(command.nickname())
                            .ownerCode(command.ownerCode())
                            .ownerFullname(command.ownerFullname())
                            .province(command.province())
                            .commune(command.commune())
                            .zone(command.zone())
                            .quarter(command.quarter())
                            .longitude(command.longitude())
                            .latitude(command.latitude())
                            .rayon(command.rayon())
                            .addressName(command.address())
                            .routeNo(command.routeNo())
                            .houseNo(command.houseNo())
                            .phoneNo(command.phoneNo())
                            .nif(command.nif())
                            .rc(command.rc())
                            .status(STATUS.ENABLE.getCode())
                            .logCreatedAt(LOGCREATED.AT())
                            .logCreatedDate(LOGCREATED.DATE())
                            .logCreatedMonth(LOGCREATED.MONTH())
                            .logCreatedYear(LOGCREATED.YEAR())
                            .build();

                    return template.insert(pharmacy);
                })
                .doOnNext(saved -> log.info("Pharmacy created: {}", saved.getPharmacyId()))
                .thenReturn(ResponseEntity.ok().build());
    }

    @Override
    public Mono<Pharmacy> update(PharmacyUpdatedCommand command) {
        return pharmacyRepository.findByPharmacyCode(command.code())
                .flatMap(pharmacy -> {
                    String oldValue = pharmacy.getPharmacyName();
                    pharmacy.setPharmacyName(command.pharmacyName());
                    pharmacy.setNickname(command.nickname());
                    pharmacy.setOwnerCode(command.ownerCode());
                    pharmacy.setOwnerFullname(command.ownerFullname());
                    pharmacy.setAddressName(command.address());
                    pharmacy.setRouteNo(command.routeNo());
                    pharmacy.setHouseNo(command.houseNo());
                    pharmacy.setPhoneNo(command.phoneNo());
                    pharmacy.setNif(command.nif());
                    pharmacy.setRc(command.rc());
                    return pharmacyRepository.save(pharmacy)
                            .flatMap(savedPharmacy -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.UPDATE_PHARMACY.getCode(),
                                        oldValue,
                                        savedPharmacy.getPharmacyName(),
                                        LOGCREATED.DATE(),
                                        savedPharmacy.getPharmacyCode(),
                                        savedPharmacy.getPharmacyName(),
                                        savedPharmacy.getOwnerFullname()
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedPharmacy);
                            });
                });
    }



    @Override
    public Mono<Pharmacy> updateAddres(PharmacyUpdatedAddressCommand command) {
        return pharmacyRepository.findByPharmacyCode(command.code())
                .flatMap(pharmacy -> {
                    String oldValue = pharmacy.getAddressName();
                    pharmacy.setProvince(command.province());
                    pharmacy.setCommune(command.commune());
                    pharmacy.setZone(command.zone());
                    pharmacy.setQuarter(command.quarter());
                    pharmacy.setLongitude(command.longitude());
                    pharmacy.setLatitude(command.latitude());
                    pharmacy.setRayon(command.rayon());
                    pharmacy.setAddressName(command.addressName());
                    return pharmacyRepository.save(pharmacy)
                            .flatMap(savedPharmacy -> {
                                CreateOperationCommand operationCommand = new CreateOperationCommand(
                                        OPERATION_NAMES.UPDATE_PHARMACY_ADDRESS.getCode(),
                                        oldValue,
                                        savedPharmacy.getAddressName(),
                                        LOGCREATED.DATE(),
                                        savedPharmacy.getPharmacyCode(),
                                        savedPharmacy.getPharmacyName(),
                                        savedPharmacy.getOwnerFullname()
                                );
                                return feignPayload.createOperation(operationCommand).thenReturn(savedPharmacy);
                            });
                });
    }
}
