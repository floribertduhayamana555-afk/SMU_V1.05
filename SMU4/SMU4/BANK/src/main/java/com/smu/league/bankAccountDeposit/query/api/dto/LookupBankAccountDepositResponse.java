package com.smu.league.bankAccountDeposit.query.api.dto;
import com.smu.league.bankAccountDeposit.query.api.response.BankAccountDepositResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Schema(name = "Lookup bankAccountDeposit response")
public record LookupBankAccountDepositResponse(boolean success, BankAccountDepositResponse bankAccountDepositResponse) implements Serializable { }
