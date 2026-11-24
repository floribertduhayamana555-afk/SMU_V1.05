package com.smu.league.expenseDet.query.api.dto;

import com.smu.league.expenseDet.query.api.response.ExpenseDetResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup expenseDet response")
public record AllLookupExpenseDetResponse(boolean success, List<ExpenseDetResponse> expenseDetResponses) implements Serializable { }
