package com.smu.league.purchase.purchaseinvoicedet.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("purchase_dets")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "PurchaseDet")
public class PurchaseDet {

    @Id
    @Column("purchase_det_id")          private String purchaseDetId;
    @Column("purchase_det_code")        private String purchaseDetCode;
    @Column("purchase_code")            private String purchaseCode;
    @Column("invoice_number")           private String invoiceNumber;
    @Column("invoice_date")             private String invoiceDate;
    @Column("lot")                      private String lot;
    @Column("supplier_code")            private String supplierCode;
    @Column("supplier_name")            private String supplierName;
    @Column("pharma_code")              private String pharmaCode;
    @Column("pharma_name")              private String pharmaName;
    @Column("drug_name")                private String drugName;
    @Column("drug_code")                private String drugCode;
    @Column("qty")                      private double qty;
    @Column("expiration")               private String expiration;
    @Column("expiration_status")        private String expirationStatus;
    @Column("expiration_validator")     private String expirationValidator;
    @Column("pa")                       private double pa;
    @Column("amount")                   private double amount;
    @Column("record_date")              private String recordDate;
    @Column("issued_by")                private String issuedBy;
    @Column("status")                   private String status;
    @Column("log_created_at")           private String logCreatedAt;
    @Column("log_created_date")         private String logCreatedDate;
    @Column("log_created_month")        private String logCreatedMonth;
    @Column("log_created_year")         private String logCreatedYear;
    @Column("family_code")              private String familyCode;
    @Column("family_name")              private String familyName;
    @Column("unit_code")                private String unitCode;
    @Column("unit_name")                private String unitName;
    @Column("type_code")                private String typeCode;
    @Column("type_name")                private String typeName;
    @Column("package_code")             private String packageCode;
    @Column("package_name")             private String packageName;
    @Column("dosage")                   private String dosage;
}
