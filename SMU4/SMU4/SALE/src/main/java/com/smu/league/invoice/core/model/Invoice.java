package com.smu.league.invoice.core.model;


import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("invoices")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Invoice")
public class Invoice {
    @Id
    @Column("invoice_id") private String invoiceId;
    @Column("invoice_code") private String invoiceCode;
    @Column("pharma_code") private String pharmaCode;
    @Column("pharma_name") private String pharmaName;
    @Column("amount") private double amount;
    @Column("qty") private double qty;
    @Column("username") private String username;
    @Column("status") private String status;
    @Column("customer_fullname") private String customerFullname;
    @Column("customer_phone") private String customerPhone;
    @Column("record_date") private String recordDate;
    @Column("log_created_at") private String logCreatedAt;
    @Column("log_created_date") private String logCreatedDate;
    @Column("log_created_month") private String logCreatedMonth;
    @Column("log_created_year") private String logCreatedYear;
}
