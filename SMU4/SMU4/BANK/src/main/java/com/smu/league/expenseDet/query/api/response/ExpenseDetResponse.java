package com.smu.league.expenseDet.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "ExpenseDet response")
public record ExpenseDetResponse(
        String expenseDetId,
        String expenseCode,
        String expenseDetCode,
        String expenseDetName,
        double amount,
        double price,
        double quantity,
        String expenseTypeCode,
        String expenseTypeName,
        String expenseDate,
        String status,
        String userFullname,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear,
        String pharmaCode,
        String pharmaName
) implements Serializable {}
