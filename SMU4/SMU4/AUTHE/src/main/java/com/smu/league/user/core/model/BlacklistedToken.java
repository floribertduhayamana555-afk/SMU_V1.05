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
@Schema(name = "Blacklisted Token response")
@JsonInclude(JsonInclude.Include.NON_NULL)
@Table("blacklisted_tokens")   // ✅ Table PostgreSQL (snake_case)
public class BlacklistedToken {

    @Id
    @Column("token")
    private String token;

    @Column("timestamp")
    private long timestamp;
}