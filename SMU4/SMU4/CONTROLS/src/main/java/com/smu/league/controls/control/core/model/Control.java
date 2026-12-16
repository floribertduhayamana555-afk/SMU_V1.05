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
    @Column("period_month")      private String periodMonth;   // comma-separated months (e.g., "2026-09,2026-10")
    @Column("period_year")       private String periodYear;    // comma-separated years (e.g., "2026,2027")
    @Column("period_start")      private String periodStart;      // Date de début de la période (format ISO: yyyy-MM-dd)
    @Column("period_end")        private String periodEnd;        // Date de fin de la période (format ISO: yyyy-MM-dd)

    // Référentiels
    @Column("pharmacy_code")       private String pharmacyCode;   // Code unique de la pharmacie
    @Column("pharmacy_name")       private String pharmacyName;   // Nom de la pharmacie
    @Column("department_code")     private String departmentCode; // Code du département
    @Column("department_name")     private String departmentName; // Nom du département
    @Column("user_code")           private String userCode;       // Code de l'utilisateur
    @Column("user_name")           private String userName;       // Nom de l'utilisateur

    // Achats (Purchases)
    @Column("total_purchase_amount")  private double totalPurchaseAmount;  // Montant total des achats
    @Column("total_purchase_count")   private double totalPurchaseCount;   // Nombre total d'achats
    @Column("total_purchase_paid")    private double totalPurchasePaid;   // Montant total des achats payés
    @Column("total_purchase_due")     private double totalPurchaseDue;    // Montant total des achats dus (dette fournisseurs)

    // Ventes (Sales)
    @Column("total_sale_amount")      private double totalSaleAmount;      // Montant total des ventes
    @Column("total_sale_count")       private double totalSaleCount;       // Nombre total de ventes
    @Column("total_sale_paid")        private double totalSalePaid;        // Montant total des ventes payées
    @Column("total_sale_due")         private double totalSaleDue;         // Montant total des ventes dues (créances clients)

    // Stock
    @Column("total_stock_value")      private double totalStockValue;     // Valeur totale du stock
    @Column("total_stock_quantity")   private double totalStockQuantity;  // Quantité totale du stock
    @Column("stock_alert_count")      private double stockAlertCount;     // Nombre d'alertes de stock (seuil dépassé)

    @Column("expired_drug_count")     private double expiredDrugCount;     // Nombre de médicaments expirés
    @Column("near_expiry_drug_count") private double nearExpiryDrugCount; // Nombre de médicaments proche de l'expiration

    // Finances
    @Column("total_expense_amount")   private double totalExpenseAmount;  // Montant total des dépenses
    @Column("total_expense_qty")      private double totalExpenseQty;      // Quantité totale des dépenses
    @Column("total_deposit_amount")   private double totalDepositAmount;   // Montant total des dépôts
    @Column("total_withdraw_amount")  private double totalWithdrawAmount;  // Montant total des retraits
    @Column("cash_balance")           private double cashBalance;          // Solde de caisse
    @Column("bank_balance")           private double bankBalance;          // Solde bancaire

    // Résultats (Results)
    @Column("gross_margin")           private double grossMargin;          // Marge brute = ventes - achats
    @Column("net_result")             private double netResult;            // Résultat net = marge brute - dépenses
    @Column("loss_amount")            private double lossAmount;           // Montant des pertes (casses, périmés)
    @Column("incident_count")         private double incidentCount;        // Nombre d'incidents
    @Column("crash_count")            private double crashCount;           // Nombre de casses

    // Audit
    @Column("control_date")           private String controlDate;          // Date du contrôle
    @Column("validated_by")           private String validatedBy;          // Validé par (nom utilisateur)
    @Column("validated_at")           private String validatedAt;          // Date de validation
    @Column("observation")            private String observation;           // Observations / commentaires

    @Column("status")                 private String status;               // Statut de l'enregistrement
    @Column("log_created_at")         private String logCreatedAt;         // Timestamp de création
    @Column("log_created_date")       private String logCreatedDate;       // Date de création
    @Column("log_created_month")      private String logCreatedMonth;      // Mois de création
    @Column("log_created_year")       private String logCreatedYear;       // Année de création
}
