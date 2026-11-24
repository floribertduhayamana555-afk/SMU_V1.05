package com.smu.league.expenseDet.query.api.dto;

import com.smu.league.expenseDet.query.api.response.ExpenseDetResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup expenseDet response")
public record LookupExpenseDetResponse(boolean success, ExpenseDetResponse expenseDetResponse) implements Serializable { }
