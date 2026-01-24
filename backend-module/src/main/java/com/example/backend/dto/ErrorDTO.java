package com.example.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ErrorDTO(
            @Schema(description = "Mensagem amigável do erro", example = "O saldo é insuficiente para a operação.")
            String mensagem,

            @Schema(description = "Código do erro", example = "404")
            int status,

            @Schema(description = "Timestamp", example = "2026-01-24T15:00:00")
            long timestamp
    ) {}

