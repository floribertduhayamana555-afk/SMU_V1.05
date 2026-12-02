package com.smu.league.settings.colline.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("collines_quarters")
@Builder
@AllArgsConstructor
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "CollineQuarter")
public class CollineQuarter {

    @Id
    @Column("colline_quarter_id") private String collineQuarterId;
    @Column("zone_id")           private String zoneId;
    @Column("colline_quarter_name") private String collineQuarterName;
}
