package com.smu.league.expenseDet.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "ExpenseDet created command")
public record ExpenseDetCreatedCommand(
        String expenseDetName,
        double price,
        double quantity,
        double amout,
        String expenseTypeCode,
        String expenseTypeName,
        String expenseDetDate) implements Serializable {
}
