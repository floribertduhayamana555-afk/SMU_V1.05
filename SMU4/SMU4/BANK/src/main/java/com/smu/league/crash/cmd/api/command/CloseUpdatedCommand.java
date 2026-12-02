package com.smu.league.crash.cmd.api.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "CloseUpdatedCommand")
public record CloseUpdatedCommand(

        String code,
        @NotNull(message = "This field is required")
        @Pattern(regexp = "^(" + "\\d{4}-\\d{2}-\\d{2}" + "|" + "\\d{4}/\\d{2}/\\d{2}" + "|" + "\\d{4}\\.\\d{2}\\.\\d{2}" + "|" + "\\d{2}/\\d{2}/\\d{4}" + "|" + "\\d{2}-\\d{2}-\\d{4}" + "|" + "\\d{2}\\.\\d{2}\\.\\d{4}" + "|" + "\\d{1,2}/\\d{1,2}/\\d{4}" + "|" + "\\d{1,2}-\\d{1,2}-\\d{4}" + "|" + "\\d{8}" + "|" + "\\d{4}-\\d{2}-\\d{2}[ T]\\d{2}:\\d{2}(:\\d{2})?(\\.\\d+)?(Z|[+-]\\d{2}:?\\d{2})?" + "|" + "\\d{4}/\\d{2}/\\d{2} \\d{2}:\\d{2}(:\\d{2})?" + "|" + "\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}(:\\d{2})?" + "|" + "\\d{2}-\\d{2}-\\d{4} \\d{2}:\\d{2}(:\\d{2})?" + "|" + "\\d{2}\\.\\d{2}\\.\\d{4} \\d{2}:\\d{2}(:\\d{2})?" + "|" + "\\d{2}:\\d{2}(:\\d{2})?" + ")$",
                message = "Expense date must be a valid date. " + "Accepted formats: yyyy-MM-dd, dd/MM/yyyy, MM/dd/yyyy, dd-MM-yyyy, " + "yyyy/MM/dd, yyyyMMdd, or with time (yyyy-MM-dd HH:mm:ss, ISO 8601, etc.)")
        String dates,
        String pharmacyCode,
        String pharmacyName,
        String username,
        double physicalAmount

) implements Serializable {}
