package com.smu.league.feign.query.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema (name = "Common Country Response")
public record CommonCountryResponse(String name, String numiric, String country) implements Serializable { }
