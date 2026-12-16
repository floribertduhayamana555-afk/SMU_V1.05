package com.smu.league.controls.control.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Control response")
public record ControlResponse(
        String controlId,
        String controlCode,
        String controlName,
        String controlType,
        String controlStatus,
        String periodMonth,
        String periodYear,
        String periodStart,
        String periodEnd,
        String pharmacyCode,
        String pharmacyName,
        String userName,
        double totalPurchaseAmount,
        double totalPurchaseCount,
        double totalPurchasePaid,
        double totalPurchaseDue,
        double totalSaleAmount,
        double totalSaleCount,
        double totalSalePaid,
        double totalSaleDue,
        double totalStockValue,
        double totalStockQuantity,
        double stockAlertCount,
        double expiredDrugCount,
        double nearExpiryDrugCount,
        double totalExpenseAmount,
        double totalExpenseQty,
        double totalDepositAmount,
        double totalWithdrawAmount,
        double cashBalance,
        double bankBalance,
        double grossMargin,
        double netResult,
        double lossAmount,
        double incidentCount,
        double crashCount,
        String controlDate,
        String validatedBy,
        String validatedAt,
        String observation,
        String status,
        String logCreatedAt,
        String logCreatedDate,
        String logCreatedMonth,
        String logCreatedYear
) implements Serializable {}
