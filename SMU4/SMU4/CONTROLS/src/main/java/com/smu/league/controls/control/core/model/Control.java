package com.smu.league.controls.control.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;


@Table("controls")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Control", description = "Contrôle mensuel")
public class Control {
    @Id
    @Column("control_id")        private String controlId;
    @Column("control_code")      private String controlCode;   // ex: CTRL-2026-09
    @Column("control_name")      private String controlName;   // ex: Contrôle mensuel Septembre 2026
    @Column("control_type")      private String controlType;   // MONTHLY, QUARTERLY, ANNUAL
    @Column("control_status")    private String controlStatus; // DRAFT, ONGOING, VALIDATED, REJECTED
    @Column("period_month")      private double periodMonth;   // 1..12
    @Column("period_year")       private double periodYear;    // 2026
    @Column("period_start")      private String periodStart;
    @Column("period_end")        private String periodEnd;

    @Column("pharmacy_code")       private String pharmacyCode;
    @Column("pharmacy_name")       private String pharmacyName;
    @Column("department_code")     private String departmentCode;
    @Column("department_name")     private String departmentName;
    @Column("user_code")           private String userCode;
    @Column("user_name")           private String userName;

    @Column("total_purchase_amount")  private double totalPurchaseAmount;
    @Column("total_purchase_count")   private double    totalPurchaseCount;
    @Column("total_purchase_paid")    private double totalPurchasePaid;
    @Column("total_purchase_due")     private double totalPurchaseDue; // dette fournisseurs

    @Column("total_sale_amount")      private double totalSaleAmount;
    @Column("total_sale_count")       private double    totalSaleCount;
    @Column("total_sale_paid")        private double totalSalePaid;
    @Column("total_sale_due")         private double totalSaleDue;      // créances clients

    @Column("total_stock_value")      private double totalStockValue;
    @Column("total_stock_quantity")   private double    totalStockQuantity;
    @Column("stock_alert_count")      private double    stockAlertCount;   // seuil dépassé

    @Column("expired_drug_count")     private double    expiredDrugCount;
    @Column("near_expiry_drug_count") private double    nearExpiryDrugCount;
    @Column("total_expense_amount")   private double totalExpenseAmount;
    @Column("total_deposit_amount")   private double totalDepositAmount;
    @Column("total_withdraw_amount")  private double totalWithdrawAmount;
    @Column("cash_balance")           private double cashBalance;
    @Column("bank_balance")           private double bankBalance;

    @Column("gross_margin")           private double grossMargin;       // ventes - achats
    @Column("net_result")             private double netResult;         // - dépenses
    @Column("loss_amount")            private double lossAmount;        // pertes/casses
    @Column("incident_count")         private double    incidentCount;
    @Column("crash_count")            private double    crashCount;        // casses

    @Column("control_date")           private String controlDate;
    @Column("validated_by")           private String validatedBy;
    @Column("validated_at")           private String validatedAt;
    @Column("observation")            private String observation;

    @Column("status")            private String status;
    @Column("log_created_at")    private String logCreatedAt;
    @Column("log_created_date")  private String logCreatedDate;
    @Column("log_created_month") private String logCreatedMonth;
    @Column("log_created_year")  private String logCreatedYear;
}
