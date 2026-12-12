package com.smu.league.feign.core.payload;

import com.smu.league.feign.cmd.*;
import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.query.dto.LookupPharmacyResponse;
import com.smu.league.feign.query.dto.LookupUserResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByProCodeAndPharmaAndExpirationQuery;
import reactor.core.publisher.Mono;

public interface FeignPayload {
    Mono<MessageResponse> verifyPharmacyCode(GetByCodeQuery query);

    Mono<MessageResponse> createCrash(CrashCreatedCommand command);

    Mono<Boolean> verifyProductNoPerisahableExistance(String code);

    Mono<Boolean> verifyProductExistance(GetByProCodeAndPharmaAndExpirationQuery query);

    Mono<MessageResponse> createStock(CreateStockCommand command);

    Mono<MessageResponse> addInStock(CreateStockCommand command);

    Mono<MessageResponse> removeInStock(UpdateStockCommand command);

    Mono<MessageResponse> createRawStock(CreateRawStockCommand command);

    Mono<MessageResponse> updateRawStock(UpdateRawCommand command);

    Mono<MessageResponse> createOperation(CreateOperationCommand command);

    Mono<MessageResponse> createIncident(CreateIncidentCommand command);

    Mono<Boolean> getProductCodeAndPerishableTypeAndVillageCodeAndExpirationByCode(GetByProCodeAndPharmaAndExpirationQuery query);

    Mono<MessageResponse> verifyDrugCode(GetByCodeQuery query);

    Mono<LookupPharmacyResponse> retreivePharmaData(GetByCodeQuery query);

    Mono<MessageResponse> checkStock(GetByCodeQuery query);
    Mono<MessageResponse> verifyCatogoryCode(GetByCodeQuery query);

    Mono<MessageResponse> verifyTypeCode(GetByCodeQuery query);

    Mono<MessageResponse> verifyUnitCode(GetByCodeQuery query);

    Mono<MessageResponse> verifyRawMaterialCode(GetByCodeQuery query);

    Mono<LookupUserResponse> getUserByUsername(String username);
}