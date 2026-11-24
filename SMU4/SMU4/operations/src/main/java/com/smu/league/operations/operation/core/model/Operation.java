package com.smu.league.operations.operation.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("operations")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "Operation", description = "Operation entity")
public class Operation {

    @Id
    @Column("operation_id") private String operationId;
    @Column("operation_code") private String operationCode;
    @Column("operation_name") private String operationName;
    @Column("old_value") private String oldValue;
    @Column("new_value") private String newValue;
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