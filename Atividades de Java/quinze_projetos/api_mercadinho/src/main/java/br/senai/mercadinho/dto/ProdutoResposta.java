package br.senai.mercadinho.dto;

import br.senai.mercadinho.modelo.Produto;

import java.math.BigDecimal;

public record ProdutoResposta(
        Long id,
        String nome,
        BigDecimal preco,
        int quantidade,
        int estoqueMinimo,
        boolean estoqueBaixo,
        CategoriaResposta categoria) {

    public static ProdutoResposta de(Produto p) {
        return new ProdutoResposta(p.getId(), p.getNome(), p.getPreco(), p.getQuantidade(),
                p.getEstoqueMinimo(), p.estaAbaixoDoMinimo(), CategoriaResposta.de(p.getCategoria()));
    }
}
