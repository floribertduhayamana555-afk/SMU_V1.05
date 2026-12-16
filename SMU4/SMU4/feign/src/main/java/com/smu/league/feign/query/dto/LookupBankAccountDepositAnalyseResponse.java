package com.smu.league.feign.query.dto;

import com.smu.league.feign.query.response.BankAccountDepositAnalyseResponse;

public record LookupBankAccountDepositAnalyseResponse(
        boolean success,
        BankAccountDepositAnalyseResponse bankAccountDepositAnalyseResponse
) {}
