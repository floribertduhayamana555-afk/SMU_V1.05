package com.smu.league.settings.stockDet.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "StockDet response")
@JsonInclude(JsonInclude.Include.NON_NULL)
@Table("stock_dets")
public class StockDet {

    @Id
    @Column("stock_det_id") private String stockDetId;

    @Column("stock_det_code") private String stockDetCode;

    @Column("product_code") private String productCode;

    @Column("product_name") private String productName;

    @Column("qty") private double qty;

    @Column("amount") private double amount;

    @Column("record_date") private String recordDate;

    @Column("pharma_code") private String pharmaCode;

    @Column("pharma_name") private String pharmaName;

    @Column("expiration") private String expiration;

    @Column("status") private String status;

    @Column("created_date") private String createdDate;

    @Column("created_at") private String createdAt;

    @Column("created_month") private String createdMonth;

    @Column("created_year") private String createdYear;
}