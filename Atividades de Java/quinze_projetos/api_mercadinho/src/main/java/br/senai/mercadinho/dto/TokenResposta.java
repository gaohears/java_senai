package br.senai.mercadinho.dto;

public record TokenResposta(
        String token,
        String tipo,
        long expiraEmMinutos,
        String nome,
        String papel) {
}
