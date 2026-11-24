package com.smu.league.expense.query.api.dto;

import com.smu.league.expense.query.api.response.ExpenseResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup expense response")
public record AllLookupExpenseResponse(boolean success, List<ExpenseResponse> expenseResponses) implements Serializable { }
