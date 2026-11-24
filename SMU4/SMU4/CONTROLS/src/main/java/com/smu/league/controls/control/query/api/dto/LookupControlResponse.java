package com.smu.league.controls.control.query.api.dto;

import com.smu.league.controls.control.query.api.response.ControlResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup control response")
public record LookupControlResponse(boolean success, ControlResponse controlResponse) implements Serializable { }
