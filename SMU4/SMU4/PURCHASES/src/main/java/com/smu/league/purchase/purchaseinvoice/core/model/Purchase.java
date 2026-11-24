package com.smu.league.purchase.purchaseinvoice.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("purchases")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Purchase")
public class Purchase {

    @Id
    @Column("purchase_id")       private String purchaseId;
    @Column("purchase_code")     private String purchaseCode;
    @Column("invoice_date")      private String invoiceDate;
    @Column("price")             private double price;
    @Column("qty")               private double qty;
    @Column("supplier_code")     private String supplierCode;
    @Column("supplier_name")     private String supplierName;
    @Column("pharma_code")       private String pharmaCode;
    @Column("pharma_name")       private String pharmaName;
    @Column("username")          private String username;
    @Column("record_date")       private String recordDate;
    @Column("status")            private String status;
    @Column("log_created_at")    private String logCreatedAt;
    @Column("log_created_date")  private String logCreatedDate;
    @Column("log_created_month") private String logCreatedMonth;
    @Column("log_created_year")  private String logCreatedYear;
}
