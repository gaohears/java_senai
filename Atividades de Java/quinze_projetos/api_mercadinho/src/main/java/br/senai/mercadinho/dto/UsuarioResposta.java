package br.senai.mercadinho.dto;

import br.senai.mercadinho.modelo.Papel;
import br.senai.mercadinho.modelo.Usuario;

// Repare: NÃO tem o campo senha
public record UsuarioResposta(Long id, String nome, String email, Papel papel) {

    public static UsuarioResposta de(Usuario u) {
        return new UsuarioResposta(u.getId(), u.getNome(), u.getEmail(), u.getPapel());
    }
}
