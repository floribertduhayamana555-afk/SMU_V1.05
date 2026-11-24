package com.smu.league.bankAccountWithdraw.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "BankAccountWithdrawCreatedCommand")
public record BankAccountWithdrawCreatedCommand(
        String motif,
        String accountNo,
        String ownerFullname,
        double amount,
        String username,
        String issued,
        String transactionNo
) implements Serializable {
}
