package com.smu.league.bankAccount.query.api.dto;

import com.smu.league.bankAccount.query.api.response.BankAccountResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup bankAccount response")
public record LookupBankAccountResponse(boolean success, BankAccountResponse bankAccountResponse) implements Serializable { }
