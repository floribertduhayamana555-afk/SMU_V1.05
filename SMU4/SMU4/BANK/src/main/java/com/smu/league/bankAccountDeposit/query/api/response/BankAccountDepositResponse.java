package com.smu.league.bankAccountDeposit.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "BankAccountDepositResponse")
public record BankAccountDepositResponse(
        String bankAccountDepositId,
        String bankAccountDepositCode,
        String motif,
        String accountNo,
        String ownerFullname,
        double amount,
        String userFullname,
        String transactionNo,
        String issuedAt,
        String status,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear
) implements Serializable {}
