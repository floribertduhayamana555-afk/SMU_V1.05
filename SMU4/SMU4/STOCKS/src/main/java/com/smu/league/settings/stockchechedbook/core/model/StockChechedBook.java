package com.smu.league.settings.stockchechedbook.core.model;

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
@Schema(name = "StockChechedBook response")
@JsonInclude(JsonInclude.Include.NON_NULL)
@Table("stock_checked_books")
public class StockChechedBook {

    @Id
    @Column("stock_checked_book_id") private String stockChechedBookId;
    @Column("stock_checked_book_code") private String stockChechedBookCode;
    @Column("shelf_code") private String shelfCode;
    @Column("shelf_name") private String shelfName;
    @Column("qty") private double qty;
    @Column("found_qty") private double foundQty;
    @Column("pharma_code") private String pharmaCode;
    @Column("pharma_name") private String pharmaName;
    @Column("username") private String username;
    @Column("status") private String status;
    @Column("qty_status") private String qtyStatus;
    @Column("created_date") private String createdDate;
    @Column("created_at") private String createdAt;
    @Column("created_month") private String createdMonth;
    @Column("created_year") private String createdYear;
}





























