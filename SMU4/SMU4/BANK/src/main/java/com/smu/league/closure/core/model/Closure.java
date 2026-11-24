package com.smu.league.closure.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("closures")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Closure")
public class Closure {

    @Id
    @Column("closure_id")        private String closureId;
    @Column("closure_code")      private String closureCode;
    @Column("username")     private String username;
    @Column("amount")   private double amount;
    @Column("physical_amount")   private double physicalAmount;
    @Column("perte")             private double perte;
    @Column("excess")            private double excess;
    @Column("pharmacy_code")     private String pharmacyCode;
    @Column("pharmacy_name")     private String pharmacyName;
    @Column("status")            private String status;
    @Column("issued_at")            private String issuedAt;
    @Column("log_created_at")    private String logCreatedAt;
    @Column("log_created_date")  private String logCreatedDate;
    @Column("log_created_month") private String logCreatedMonth;
    @Column("log_created_year")  private String logCreatedYear;
}
