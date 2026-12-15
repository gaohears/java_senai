package br.senai.mercadinho.dto;

import br.senai.mercadinho.modelo.Categoria;

public record CategoriaResposta(Long id, String nome) {

    public static CategoriaResposta de(Categoria c) {
        return c == null ? null : new CategoriaResposta(c.getId(), c.getNome());
    }
}
