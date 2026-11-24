package com.smu.league.operations.incident.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("incidents")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Incident")
public class Incident {

    @Id
    @Column("incident_id") private String incidentId;
    @Column("incident_code") private String incidentCode;
    @Column("incident_name") private String incidentName;
    @Column("product_code") private String productCode;
    @Column("product_name") private String productName;
    @Column("qty") private double qty;
    @Column("price") private double price;
    @Column("amount") private double amount;
    @Column("purchase_code") private String purchaseCode;
    @Column("record_date") private String recordDate;
    @Column("pharma_code") private String pharmaCode;
    @Column("pharma_name") private String pharmaName;
    @Column("username") private String username;
    @Column("status") private String status;
    @Column("created_date") private String createdDate;
    @Column("created_at") private String createdAt;
    @Column("created_month") private String createdMonth;
    @Column("created_year") private String createdYear;
}