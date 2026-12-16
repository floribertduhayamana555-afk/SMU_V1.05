package com.smu.league.feign.query.dto;

import com.smu.league.feign.query.response.ClosureAnalyseResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Schema(name = "LookupClosureAnalyseResponse")
public record LookupClosureAnalyseResponse(boolean success, ClosureAnalyseResponse closureAnalyseResponse) implements Serializable { }
