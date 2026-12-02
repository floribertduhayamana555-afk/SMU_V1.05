package com.smu.league.expense.cmd.api.command;

import com.smu.league.expenseDet.cmd.api.command.ExpenseDetCreatedCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;
import java.util.List;

@Schema(name = "Expense created command")
public record ExpenseCreatedCommand(
        String pharmaCode,
        String pharmaName,
        String amount,
        String username,
        double size,
        List<ExpenseDetCreatedCommand> expenseDetCreatedCommandList
) implements Serializable {
}
