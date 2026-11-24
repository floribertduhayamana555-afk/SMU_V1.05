package com.smu.league.bankAccount.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "BankAccountCreatedCommand")
public record BankAccountCreatedCommand(
        String bankName,
        String accountNo,
        String address,
        String ownerFullname,
        double amount
) implements Serializable {
}
