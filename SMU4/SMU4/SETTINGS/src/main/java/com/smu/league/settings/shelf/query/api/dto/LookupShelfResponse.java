package com.smu.league.settings.shelf.query.api.dto;

import com.smu.league.settings.shelf.query.api.response.ShelfResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Lookup shelf response")
public record LookupShelfResponse(boolean success, ShelfResponse shelfResponse) implements Serializable { }
