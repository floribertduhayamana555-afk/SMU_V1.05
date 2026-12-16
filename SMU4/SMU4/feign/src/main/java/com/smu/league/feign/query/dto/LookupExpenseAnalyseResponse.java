package com.smu.league.feign.query.dto;

import com.smu.league.feign.query.response.ExpenseAnalyseResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "LookupExpenseAnalyseResponse")
public record LookupExpenseAnalyseResponse(boolean success, ExpenseAnalyseResponse expenseAnalyseResponse) implements Serializable { }
