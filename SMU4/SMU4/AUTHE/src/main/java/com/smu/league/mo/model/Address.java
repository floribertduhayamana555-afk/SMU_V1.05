package com.smu.league.mo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("addresses")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Address")
public class Address {

    @Id
    @Column("address_id") private String addressId;
    @Column("address_code") private String addressCode;
    @Column("localy") private String localy;
    @Column("street_no") private String streetNo;
    @Column("house_no") private String houseNo;
    @Column("country_code") private String countryCode;
    @Column("country_name") private String countryName;
    @Column("province_id") private String provinceId;
    @Column("province_name") private String provinceName;
    @Column("commune_id") private String communeId;
    @Column("commune_name") private String communeName;
    @Column("zone_id") private String zoneId;
    @Column("zone_name") private String zoneName;
    @Column("colline_id") private String collineId;
    @Column("colline_name") private String collineName;
    @Column("quarter_id") private String quarterId;
    @Column("quarter_name") private String quarterName;
}