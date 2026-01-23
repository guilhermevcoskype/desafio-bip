package com.example.backend.dto;

public record ErrorDTO(
            String mensagem,
            int status,
            long timestamp
    ) {}

