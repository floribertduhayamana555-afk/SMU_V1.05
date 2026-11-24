package com.smu.league.role.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "Role response")
@JsonInclude(JsonInclude.Include.NON_NULL)
@Table("roles")
public class Role {

    @Id
    @Column("role_id")
    private String roleId;

    @Column("role_code")
    private String roleCode;

    @Column("role_name")
    private String roleName;

    @Column("description")
    private String description;

    @Column("permissions")
    private String permissions;
}