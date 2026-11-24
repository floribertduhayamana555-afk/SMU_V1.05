package com.smu.league.common.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Common response")
public record CommonResponse(String code, String name) implements Serializable {}
