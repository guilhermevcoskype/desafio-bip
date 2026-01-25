package com.example.backend.dto;

import com.example.ejb.model.Beneficio;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record BeneficioDTO(
        @Schema(description = "ID único gerado pelo banco", example = "1")
        Long id,

        @Schema(description = "Nome do benefício", example = "Vale Refeição")
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100)
        String nome,

        @Schema(description = "Descrição detalhada", example = "Crédito mensal para alimentação")
        @Size(max = 255)
        String descricao,

        @Schema(description = "Saldo disponível", example = "550.00")
        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
        BigDecimal valor,

        @Schema(description = "Status do registro", example = "true")
        boolean ativo,

        @Schema(description = "Número da versão para Locking Otimista", example = "0")
        long version
) {
    // Método para converter DTO -> Entidade (Criação)
    public Beneficio toEntity() {
        Beneficio entidade = new Beneficio();
        entidade.setId(this.id);
        entidade.setNome(this.nome);
        entidade.setDescricao(this.descricao);
        entidade.setValor(this.valor);
        entidade.setAtivo(this.ativo);
        entidade.setVersion(this.version);
        return entidade;
    }

    // Método estático para converter Entidade -> DTO (Retorno)
    public static BeneficioDTO fromEntity(Beneficio entidade) {
        return new BeneficioDTO(
                entidade.getId(),
                entidade.getNome(),
                entidade.getDescricao(),
                entidade.getValor(),
                entidade.isAtivo(),
                entidade.getVersion()
        );
    }
}