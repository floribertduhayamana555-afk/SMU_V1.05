package com.smu.league.crash.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("crashes")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Crash")
public class Crash {

    @Id
    @Column("crash_id")          private String crashId;
    @Column("crash_code")        private String crashCode;
    @Column("amount")            private double amount;
    @Column("username")          private String username;
    @Column("pharmacy_code")     private String pharmacyCode;
    @Column("pharmacy_name")     private String pharmacyName;
    @Column("motif")             private String motif;
    @Column("status")            private String status;
    @Column("log_created_at")    private String logCreatedAt;
    @Column("log_created_date")  private String logCreatedDate;
    @Column("log_created_month") private String logCreatedMonth;
    @Column("log_created_year")  private String logCreatedYear;
}
