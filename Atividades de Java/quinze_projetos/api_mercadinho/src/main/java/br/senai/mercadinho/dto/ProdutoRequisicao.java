package br.senai.mercadinho.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

// As anotações validam o JSON ANTES de chegar no código (com @Valid no controller).
public record ProdutoRequisicao(
        @Schema(example = "Café 500g")
        @NotBlank(message = "é obrigatório") @Size(max = 120) String nome,

        @Schema(example = "18.90")
        @NotNull(message = "é obrigatório") @PositiveOrZero(message = "não pode ser negativo")
        @Digits(integer = 8, fraction = 2, message = "no máximo 2 casas decimais") BigDecimal preco,

        @Schema(example = "40", description = "Usado só no cadastro. Depois, use entrada/saída.")
        @PositiveOrZero(message = "não pode ser negativa") Integer quantidade,

        @Schema(example = "10")
        @NotNull(message = "é obrigatório") @PositiveOrZero(message = "não pode ser negativo") Integer estoqueMinimo,

        @Schema(example = "2", description = "Id da categoria (opcional)")
        Long categoriaId) {
}
