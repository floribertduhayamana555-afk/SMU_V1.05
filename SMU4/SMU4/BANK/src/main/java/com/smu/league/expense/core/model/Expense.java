package com.smu.league.expense.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("expenses")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Expense")
public class Expense {

    @Id
    @Column("expense_id")        private String expenseId;
    @Column("expense_code")      private String expenseCode;
    @Column("amount")            private String amount;
    @Column("pharma_code")          private String pharmaCode;
    @Column("pharma_name")          private String pharmaName;
    @Column("status")            private String status;
    @Column("user_fullname")     private String userFullname;
    @Column("expense_date")      private String expenseDate;
    @Column("log_created_at")    private String logCreatedAt;
    @Column("log_created_date")  private String logCreatedDate;
    @Column("log_created_month") private String logCreatedMonth;
    @Column("log_created_year")  private String logCreatedYear;
}
