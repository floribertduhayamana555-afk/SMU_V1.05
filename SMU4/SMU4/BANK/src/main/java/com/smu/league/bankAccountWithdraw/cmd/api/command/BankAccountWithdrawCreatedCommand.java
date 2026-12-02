package com.smu.league.bankAccountWithdraw.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "BankAccountWithdrawCreatedCommand")
public record BankAccountWithdrawCreatedCommand(
        String accountNo,
        String ownerFullname,
        double amount,
        String pharmacyCode,
        String pharmacyName,
        String username,
        String issued,
        String transactionNo
) implements Serializable {
}
