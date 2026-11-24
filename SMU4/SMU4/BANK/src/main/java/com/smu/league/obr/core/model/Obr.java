package com.smu.league.obr.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("obrs")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Obr")
public class Obr {

    @Id
    @Column("obr_id")              private String obrId;
    @Column("obr_code")            private String obrCode;
    @Column("collector_fullname")  private String collectorFullname;
    @Column("amount")              private String amount;
    @Column("account_obr")         private String accountObr;
    @Column("period")              private String period;
    @Column("nif")                 private String nif;
    @Column("owner")               private String owner;
    @Column("status")              private String status;
    @Column("user_fullname")       private String userFullname;
    @Column("log_created_at")      private String logCreatedAt;
    @Column("log_created_month")   private String logCreatedMonth;
    @Column("log_created_year")    private String logCreatedYear;
    @Column("log_created_date")    private String logCreatedDate;
}
