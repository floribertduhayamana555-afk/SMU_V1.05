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
@Schema(name = "log failed")
@JsonInclude(JsonInclude.Include.NON_NULL)
@Table("logfailed")
public class Logfailed {

    @Id @Column("logfailed") private String logfailed;
    @Column("logfailed_code") private String logfailedCode;
    @Column("username") private String username;
    @Column("ip_address") private String ipAddress;
    @Column("user_agent") private String userAgent;
    @Column("device_type") private String deviceType;
    @Column("operating_system") private String operatingSystem;
    @Column("browser") private String browser;
    @Column("country") private String country;
    @Column("city") private String city;
    @Column("failure_reason") private String failureReason;
    @Column("log_created_date") private String logCreatedDate;
    @Column("log_created_at") private String logCreatedAt;
    @Column("log_created_month") private String logCreatedMonth;
    @Column("log_created_year") private String logCreatedYear;
    @Column("log_updated_date") private String logUpdatedDate;
}