package com.smu.league.feign.query.dto;

import com.smu.league.feign.query.response.BankAccountWithdrawAnalyseResponse;

public record LookupBankAccountWithdrawAnalyseResponse(
        boolean success,
        BankAccountWithdrawAnalyseResponse bankAccountWithdrawAnalyseResponse
) {}
