package com.smu.league.settings.shelf.query.api.dto;

import com.smu.league.settings.shelf.query.api.response.ShelfResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.util.List;

@Schema(name = "All lookup shelf response")
public record AllLookupShelfResponse(boolean success, List<ShelfResponse> shelfResponses) implements Serializable { }
