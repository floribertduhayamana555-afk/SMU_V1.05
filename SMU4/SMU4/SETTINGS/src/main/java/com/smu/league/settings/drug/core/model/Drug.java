package com.smu.league.settings.drug.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("drugs")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Drug")
public class Drug {

    @Id
    @Column("drug_id")        private String drugId;
    @Column("drug_code")      private String drugCode;
    @Column("drug_name")      private String drugName;
    @Column("shelf_code")     private String shelfCode;
    @Column("shelf_name")     private String shelfName;
    @Column("generic_name")   private String genericName;
    @Column("grp_medicine")   private String grpMedicine;
    @Column("status")         private String status;
    @Column("log_created_at")    private String logCreatedAt;
    @Column("log_created_date")  private String logCreatedDate;
    @Column("log_created_month") private String logCreatedMonth;
    @Column("log_created_year")  private String logCreatedYear;
}























