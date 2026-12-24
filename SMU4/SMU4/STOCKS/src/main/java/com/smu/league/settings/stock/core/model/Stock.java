package com.smu.league.settings.stock.core.model;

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
@Schema(name = "Stock response")
@JsonInclude(JsonInclude.Include.NON_NULL)
@Table("stocks")
public class Stock {

    @Id
    @Column("stock_id") private String stockId;
    @Column("stock_code") private String stockCode;
    @Column("product_code") private String productCode;
    @Column("product_name") private String productName;
    @Column("shelf_code") private String shelfCode;
    @Column("shelf_name") private String shelfName;
    @Column("lot") private String lot;
    @Column("family_code") private String familyCode;
    @Column("family_name") private String familyName;  //    \/V
    @Column("unit_code") private String unitCode;
    @Column("unit_name") private String unitName;
    @Column("type_code") private String typeCode;
    @Column("type_name") private String typeName;
    @Column("package_code") private String packageCode;
    @Column("package_name") private String packageName;
    @Column("dosage") private String dosage;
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





























