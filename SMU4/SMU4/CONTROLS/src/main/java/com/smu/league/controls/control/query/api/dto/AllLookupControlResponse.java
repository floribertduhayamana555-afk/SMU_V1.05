package com.smu.league.controls.control.query.api.dto;

import com.smu.league.controls.control.query.api.response.ControlResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All  lookup control response")
public record AllLookupControlResponse(boolean success, List<ControlResponse> controlResponses) implements Serializable { }
