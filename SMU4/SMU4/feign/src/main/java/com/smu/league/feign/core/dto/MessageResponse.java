package com.smu.league.feign.core.dto;


import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Message response")
public record MessageResponse(
        boolean success,
        String message
) implements Serializable {
}
