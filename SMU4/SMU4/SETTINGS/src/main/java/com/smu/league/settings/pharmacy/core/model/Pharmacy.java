package com.smu.league.settings.pharmacy.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("pharmacies")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Pharmacy")
public class Pharmacy {

    @Id
    @Column("pharmacy_id")        private String pharmacyId;
    @Column("pharmacy_code")      private String pharmacyCode;
    @Column("pharmacy_name")      private String pharmacyName;
    @Column("nickname")           private String nickname;
    @Column("owner_code")         private String ownerCode;
    @Column("owner_fullname")     private String ownerFullname;
    @Column("province") private String province;
    @Column("commune") private String commune;
    @Column("zone") private String zone;
    @Column("quarter") private String quarter;
    @Column("longitude") private String longitude;
    @Column("latitude") private String latitude;
    @Column("rayon") private String rayon;
    @Column("address_name") private String addressName;
    @Column("route_no")           private String routeNo;
    @Column("house_no")           private String houseNo;
    @Column("phone_no")           private String phoneNo;
    @Column("nif")                private String nif;
    @Column("rc")                 private String rc;
    @Column("status")             private String status;
    @Column("log_created_at")     private String logCreatedAt;
    @Column("log_created_month")  private String logCreatedMonth;
    @Column("log_created_year")   private String logCreatedYear;
    @Column("log_created_date")   private String logCreatedDate;
}
