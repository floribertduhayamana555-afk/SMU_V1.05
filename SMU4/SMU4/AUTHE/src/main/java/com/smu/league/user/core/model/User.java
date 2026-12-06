package com.smu.league.user.core.model;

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
@Schema(name = "User response")
@JsonInclude(JsonInclude.Include.NON_NULL)
@Table("users")
public class User {

    @Id @Column("user_id") private String userId;
    @Column("user_code") private String userCode;
    @Column("username") private String username;
    @Column("fullname") private String fullname;
    @Column("phone_no") private String phoneNo;
    @Column("email") private String email;
    @Column("country_code") private String countryCode;//other countries
    @Column("country_name") private String countryName;
    @Column("province") private String province;
    @Column("commune") private String commune;
    @Column("zone") private String zone;
    @Column("quarter") private String quarter;
    @Column("longitude") private String longitude;
    @Column("latitude") private String latitude;
    @Column("address_name") private String addressName;
    @Column("rayon") private String rayon;
    @Column("status_geo") private String statusGeo;//
    @Column("pharma_name") private String pharmaName;
    @Column("pharma_code") private String pharmaCode;
    @Column("password") private String password;
    @Column("role_code") private String roleCode;
    @Column("role_name") private String roleName;
    @Column("status") private String status;
    @Column("image")   private String image;
    @Column("log_created_date") private String logCreatedDate;
    @Column("log_created_at") private String logCreatedAt;
    @Column("log_created_month") private String logCreatedMonth;
    @Column("log_created_year") private String logCreatedYear;
    @Column("log_updated_date") private String logUpdatedDate;
}