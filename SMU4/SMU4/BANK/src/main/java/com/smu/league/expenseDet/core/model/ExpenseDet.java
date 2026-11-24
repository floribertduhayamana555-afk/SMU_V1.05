package com.smu.league.expenseDet.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("expense_dets")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "ExpenseDet")
public class ExpenseDet {

    @Id
    @Column("expense_det_id")        private String expenseDetId;
    @Column("expense_code")          private String expenseCode;
    @Column("pharma_code")          private String pharmaCode;
    @Column("pharma_name")          private String pharmaName;
    @Column("expense_det_code")      private String expenseDetCode;
    @Column("expense_det_name")      private String expenseDetName;
    @Column("amount")                private double amount;
    @Column("price")                private double price;
    @Column("quantity")              private double quantity;
    @Column("expense_type_code")     private String expenseTypeCode;
    @Column("expense_type_name")     private String expenseTypeName;
    @Column("expense_date")          private String expenseDate;
    @Column("status")                private String status;
    @Column("user_fullname")         private String userFullname;
    @Column("log_created_at")        private String logCreatedAt;
    @Column("log_created_date")      private String logCreatedDate;
    @Column("log_created_month")     private String logCreatedMonth;
    @Column("log_created_year")      private String logCreatedYear;
}
