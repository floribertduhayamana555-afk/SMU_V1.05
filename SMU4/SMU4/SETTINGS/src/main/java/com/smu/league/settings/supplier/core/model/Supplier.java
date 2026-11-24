package com.smu.league.settings.supplier.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("suppliers")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Supplier")
public class Supplier {

    @Id
    @Column("supplier_id")       private String supplierId;
    @Column("supplier_code")     private String supplierCode;
    @Column("supplier_name")     private String supplierName;
    @Column("nickname")          private String nickname;
    @Column("phone_no")          private String phoneNo;
    @Column("nif")               private String nif;
    @Column("rc")                private String rc;
    @Column("address")           private String address;
    @Column("route_no")          private String routeNo;
    @Column("house_no")          private String houseNo;
    @Column("status")            private String status;
    @Column("log_created_at")    private String logCreatedAt;
    @Column("log_created_date")  private String logCreatedDate;
    @Column("log_created_month") private String logCreatedMonth;
    @Column("log_created_year")  private String logCreatedYear;
}
