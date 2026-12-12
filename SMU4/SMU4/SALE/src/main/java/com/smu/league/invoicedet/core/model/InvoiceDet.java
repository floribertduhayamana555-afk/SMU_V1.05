package com.smu.league.invoicedet.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("invoice_dets")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "InvoiceDet")
public class InvoiceDet {

    @Id
    @Column("invoice_det_id") private String invoiceDetId;
    @Column("invoice_det_code") private String invoiceDetCode;
    @Column("invoice_code") private String invoiceCode;
    @Column("pharma_code") private String pharmaCode;
    @Column("pharma_name") private String pharmaName;
    @Column("drug_code") private String drugCode;
    @Column("drug_name") private String drugName;
    @Column("qty") private double qty;
    @Column("price") private double price;
    @Column("amount") private double amount;
    @Column("username") private String username;
    @Column("record_date") private String recordDate;
    @Column("status") private String status;
    @Column("customer_fullname") private String customerFullname;
    @Column("customer_phone") private String customerPhone;
    @Column("log_created_at") private String logCreatedAt;
    @Column("log_created_date") private String logCreatedDate;
    @Column("log_created_month") private String logCreatedMonth;
    @Column("log_created_year") private String logCreatedYear;
}
