package com.smu.league.controls.control.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Control created command")
public record ControlCreatedCommand(String controlName, String controlType, String controlStatus, double periodMonth,
                                    double periodYear, String periodStart, String periodEnd, String pharmacyCode,
                                    String pharmacyName, String departmentCode, String departmentName, String userCode,
                                    String userName, double totalPurchaseAmount, double totalPurchaseCount,
                                    double totalPurchasePaid, double totalPurchaseDue, double totalSaleAmount,
                                    double totalSaleCount, double totalSalePaid, double totalSaleDue,
                                    double totalStockValue, double totalStockQuantity, double stockAlertCount,
                                    double expiredDrugCount, double nearExpiryDrugCount, double totalExpenseAmount,
                                    double totalDepositAmount, double totalWithdrawAmount, double cashBalance,
                                    double bankBalance, double grossMargin, double netResult, double lossAmount,
                                    double incidentCount, double crashCount, String controlDate, String validatedBy,
                                    String validatedAt, String observation) implements Serializable {
}
