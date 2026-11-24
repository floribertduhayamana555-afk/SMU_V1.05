package com.smu.league.expense.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Expense response")
public record ExpenseResponse(
        String expenseId,
        String expenseCode,
        String amount,
        String status,
        String userFullname,
        String expenseDate,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear,
        String pharmaCode,
        String pharmaName
) implements Serializable {}
