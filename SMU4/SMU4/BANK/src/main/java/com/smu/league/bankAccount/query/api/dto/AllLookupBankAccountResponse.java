package com.smu.league.bankAccount.query.api.dto;

import com.smu.league.bankAccount.query.api.response.BankAccountResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All  lookup bankAccount response")
public record AllLookupBankAccountResponse(boolean success, List<BankAccountResponse> bankAccountResponses) implements Serializable { }
