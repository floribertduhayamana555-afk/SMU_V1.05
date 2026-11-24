package com.smu.league.bankAccountWithdraw.query.api.dto;
import com.smu.league.bankAccountWithdraw.query.api.response.BankAccountWithdrawResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Schema(name = "Lookup bankAccountWithdraw response")
public record LookupBankAccountWithdrawResponse(boolean success, BankAccountWithdrawResponse bankAccountWithdrawResponse) implements Serializable { }
