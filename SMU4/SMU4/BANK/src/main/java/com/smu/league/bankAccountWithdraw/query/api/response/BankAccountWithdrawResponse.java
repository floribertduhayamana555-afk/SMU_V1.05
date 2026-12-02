package com.smu.league.bankAccountWithdraw.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "BankAccountWithdrawResponse")
public record BankAccountWithdrawResponse(
        String bankAccountWithdrawId,
        String bankAccountWithdrawCode,
        String motif,
        String accountNo,
        String ownerFullname,
        double amount,
        String username,
        String transactionNo,
        String issuedAt,
        String status,
        String pharmacyCode,
        String pharmacyName,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear
) implements Serializable {}
