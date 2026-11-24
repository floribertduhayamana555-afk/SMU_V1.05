package com.smu.league.bankAccountWithdraw.query.api.dto;

import com.smu.league.bankAccountWithdraw.query.api.response.BankAccountWithdrawResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "AllLookupBankAccountWithdrawResponse")
public record AllLookupBankAccountWithdrawResponse(boolean success, List<BankAccountWithdrawResponse> bankAccountWithdrawResponses) implements Serializable { }
