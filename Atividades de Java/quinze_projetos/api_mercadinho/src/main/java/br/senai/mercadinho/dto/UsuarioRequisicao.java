package br.senai.mercadinho.dto;

import br.senai.mercadinho.modelo.Papel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record UsuarioRequisicao(
        @Schema(example = "Maria Caixa")
        @NotBlank(message = "é obrigatório") @Size(max = 100) String nome,

        @Schema(example = "maria@mercadinho.com")
        @NotBlank(message = "é obrigatório") @Email(message = "precisa ser um e-mail válido") String email,

        @Schema(example = "senhaForte123")
        @NotBlank(message = "é obrigatória") @Size(min = 8, message = "precisa ter pelo menos 8 caracteres") String senha,

        @Schema(example = "FUNCIONARIO")
        @NotNull(message = "é obrigatório (ADMIN ou FUNCIONARIO)") Papel papel) {
}
