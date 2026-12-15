package br.senai.mercadinho.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequisicao(
        @Schema(example = "Hortifruti")
        @NotBlank(message = "é obrigatório") @Size(max = 60) String nome) {
}
