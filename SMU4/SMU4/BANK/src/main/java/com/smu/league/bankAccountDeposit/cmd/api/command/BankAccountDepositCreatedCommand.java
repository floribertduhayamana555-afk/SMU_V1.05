package com.smu.league.bankAccountDeposit.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "BankAccountDepositCreatedCommand")
public record BankAccountDepositCreatedCommand(
        String accountNo,
        String ownerFullname,
        double amount,
        String pharmacyCode,
        String pharmacyName,
        String username,
        String issuedAt,
        String transactionNo
) implements Serializable {
}
