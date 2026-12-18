package com.smu.league.feign.core.payload;

import com.smu.league.feign.cmd.*;
import com.smu.league.feign.core.dto.MessageResponse;
import com.smu.league.feign.query.dto.LookupBankAccountDepositAnalyseResponse;
import com.smu.league.feign.query.dto.LookupBankAccountWithdrawAnalyseResponse;
import com.smu.league.feign.query.dto.LookupClosureAnalyseResponse;
import com.smu.league.feign.query.dto.LookupCrashAnalyseResponse;
import com.smu.league.feign.query.dto.LookupDrugResponse;
import com.smu.league.feign.query.dto.LookupExpenseAnalyseResponse;
import com.smu.league.feign.query.dto.LookupPharmacyResponse;
import com.smu.league.feign.query.dto.LookupPurchaseAnalyseResponse;
import com.smu.league.feign.query.dto.LookupSaleAnalyseResponse;
import com.smu.league.feign.query.dto.LookupStockAnalyseResponse;
import com.smu.league.feign.query.dto.LookupUserResponse;
import com.smu.league.feign.query.query.GetByAnalysisQuery;
import com.smu.league.feign.query.query.GetByBankAccountDepositAnalysisQuery;
import com.smu.league.feign.query.query.GetByBankAccountWithdrawAnalysisQuery;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.feign.query.query.GetByClosureAnalysisQuery;
import com.smu.league.feign.query.query.GetByCrashAnalysisQuery;
import com.smu.league.feign.query.query.GetByProCodeAndPharmaAndExpirationQuery;
import com.smu.league.feign.query.query.GetByPurchaseAnalysisQuery;
import com.smu.league.feign.query.query.GetBySaleAnalysisQuery;
import com.smu.league.feign.query.query.GetByStockAnalysisQuery;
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

    Mono<LookupDrugResponse> retreiveDrugData(GetByCodeQuery query);

    Mono<LookupPharmacyResponse> retreivePharmaData(GetByCodeQuery query);

    Mono<LookupExpenseAnalyseResponse> retreiveExpenseAnalysisData(GetByAnalysisQuery query);

    Mono<LookupPurchaseAnalyseResponse> retreivePurchaseAnalysisData(GetByPurchaseAnalysisQuery query);

    Mono<LookupSaleAnalyseResponse> retreiveSaleAnalysisData(GetBySaleAnalysisQuery query);

    Mono<LookupStockAnalyseResponse> retreiveStockAnalysisData(GetByStockAnalysisQuery query);

    Mono<LookupClosureAnalyseResponse> retreiveClosureAnalysisData(GetByClosureAnalysisQuery query);

    Mono<LookupCrashAnalyseResponse> retreiveCrashAnalysisData(GetByCrashAnalysisQuery query);

    Mono<LookupBankAccountDepositAnalyseResponse> retreiveBankAccountDepositAnalysisData(GetByBankAccountDepositAnalysisQuery query);

    Mono<LookupBankAccountWithdrawAnalyseResponse> retreiveBankAccountWithdrawAnalysisData(GetByBankAccountWithdrawAnalysisQuery query);

    Mono<MessageResponse> checkStock(GetByCodeQuery query);
    Mono<MessageResponse> verifyCatogoryCode(GetByCodeQuery query);

    Mono<MessageResponse> verifyTypeCode(GetByCodeQuery query);

    Mono<MessageResponse> verifyUnitCode(GetByCodeQuery query);

    Mono<MessageResponse> verifyRawMaterialCode(GetByCodeQuery query);

    Mono<LookupUserResponse> getUserByUsername(String username);
}