package com.smu.league.bankAccount.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("bank_accounts")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "BankAccount")
public class BankAccount {
    @Id
    @Column("bank_account_id")     private String bankAccountId;
    @Column("bank_account_code")     private String bankAccountCode;
    @Column("bank_name")          private String bankName;
    @Column("account_no")         private String accountNo;
    @Column("address")            private String address;
    @Column("owner_fullname")     private String ownerFullname;
    @Column("amount")             private double amount;
    @Column("status")             private String status;
    @Column("log_created_at")     private String logCreatedAt;
    @Column("log_created_date")   private String logCreatedDate;
    @Column("log_created_month")  private String logCreatedMonth;
    @Column("log_created_year")   private String logCreatedYear;
}