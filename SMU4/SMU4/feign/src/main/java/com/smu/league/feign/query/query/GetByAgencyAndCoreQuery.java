package com.smu.league.feign.query.query;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.io.Serializable;

@Schema(name = "Find by agency and core query")
public record GetByAgencyAndCoreQuery(
        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^[A-Z0-9]{6,}$", message = "Ce champ doit avoir au moins 6 caractères!")
        String agency,
        @NotNull(message = "Ce champ est obligatoire")
        @Pattern(regexp = "^[A-Z0-9]{6,}$", message = "Ce champ doit avoir au moins 6 caractères!")
        String core) implements Serializable {}
