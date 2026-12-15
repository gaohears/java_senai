package br.senai.mercadinho.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// DTO (Data Transfer Object): o formato do JSON que ENTRA ou SAI da API.
// Separar DTO da entidade evita, por exemplo, devolver a senha do usuário no JSON.
public record LoginRequisicao(
        @Schema(example = "admin@mercadinho.com")
        @NotBlank @Email String email,

        @NotBlank String senha) {
}
