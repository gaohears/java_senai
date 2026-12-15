package br.senai.mercadinho.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MovimentacaoRequisicao(
        @Schema(example = "5")
        @NotNull(message = "é obrigatória") @Positive(message = "precisa ser maior que zero") Integer quantidade) {
}
