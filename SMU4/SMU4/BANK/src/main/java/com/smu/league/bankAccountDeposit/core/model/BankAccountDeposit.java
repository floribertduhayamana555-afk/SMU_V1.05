package com.smu.league.bankAccountDeposit.core.model;


import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("bank_account_deposits")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "BankAccountDeposit")
public class BankAccountDeposit {

    @Id
    @Column("bank_account_deposit_id")     private String bankAccountDepositId;
    @Column("bank_account_deposit_code")   private String bankAccountDepositCode;
    @Column("motif")                       private String motif;
    @Column("account_no")                  private String accountNo;
    @Column("owner_fullname")              private String ownerFullname;
    @Column("amount")                      private double amount;
    @Column("pharmacy_code")     private String pharmacyCode;
    @Column("pharmacy_name")     private String pharmacyName;
    @Column("username")                    private String username;
    @Column("transaction_no")              private String transactionNo;
    @Column("issued_at")                   private String issuedAt;
    @Column("status")                      private String status;
    @Column("log_created_at")              private String logCreatedAt;
    @Column("log_created_date")            private String logCreatedDate;
    @Column("log_created_month")           private String logCreatedMonth;
    @Column("log_created_year")            private String logCreatedYear;
}