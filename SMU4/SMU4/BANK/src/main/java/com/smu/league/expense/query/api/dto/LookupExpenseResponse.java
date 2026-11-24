package com.smu.league.expense.query.api.dto;

import com.smu.league.expense.query.api.response.ExpenseResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup expense response")
public record LookupExpenseResponse(boolean success, ExpenseResponse expenseResponse) implements Serializable { }
