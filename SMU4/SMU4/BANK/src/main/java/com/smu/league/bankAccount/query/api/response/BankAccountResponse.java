package com.smu.league.bankAccount.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "BankAccount response")
public record BankAccountResponse(
        String bankAccountId,
        String bankName,
        String accountNo,
        String address,
        String ownerFullname,
        double amount,
        String status,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear
) implements Serializable {}
