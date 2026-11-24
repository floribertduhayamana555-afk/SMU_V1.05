package com.smu.league.settings.shelf.query.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(name = "Shelf response")
public record ShelfResponse(
        String shelfId,
        String shelfCode,
        String shelfName
) implements Serializable {}
