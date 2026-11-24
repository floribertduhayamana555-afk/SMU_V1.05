package com.smu.league.bankAccountDeposit.query.api.dto;

import com.smu.league.bankAccountDeposit.query.api.response.BankAccountDepositResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "AllLookupBankAccountDepositResponse")
public record AllLookupBankAccountDepositResponse(boolean success, List<BankAccountDepositResponse> bankAccountDepositResponses) implements Serializable { }
