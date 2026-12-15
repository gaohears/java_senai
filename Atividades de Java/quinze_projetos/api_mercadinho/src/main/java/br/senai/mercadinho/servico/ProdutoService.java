package br.senai.mercadinho.servico;

import br.senai.mercadinho.dto.ProdutoRequisicao;
import br.senai.mercadinho.dto.ProdutoResposta;
import br.senai.mercadinho.erro.RecursoNaoEncontradoException;
import br.senai.mercadinho.modelo.Categoria;
import br.senai.mercadinho.modelo.Produto;
import br.senai.mercadinho.repositorio.ProdutoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProdutoService {
    private final ProdutoRepository repositorio;
    private final CategoriaService categoriaService;

    public ProdutoService(ProdutoRepository repositorio, CategoriaService categoriaService) {
        this.repositorio = repositorio;
        this.categoriaService = categoriaService;
    }

    public Page<ProdutoResposta> listar(String nome, Pageable paginacao) {
        String filtro = (nome == null) ? "" : nome.trim();
        return repositorio.findByNomeContainingIgnoreCase(filtro, paginacao).map(ProdutoResposta::de);
    }

    public ProdutoResposta buscar(Long id) {
        return ProdutoResposta.de(buscarEntidade(id));
    }

    public List<ProdutoResposta> estoqueBaixo() {
        return repositorio.buscarEstoqueBaixo().stream().map(ProdutoResposta::de).toList();
    }

    public ProdutoResposta criar(ProdutoRequisicao dados) {
        int quantidade = (dados.quantidade() == null) ? 0 : dados.quantidade();
        Produto novo = new Produto(dados.nome().trim(), dados.preco(), quantidade,
                dados.estoqueMinimo(), categoriaOuNull(dados.categoriaId()));
        return ProdutoResposta.de(repositorio.save(novo));
    }

    // A quantidade NÃO muda pelo PUT: só por entrada/saída (fica registrado o motivo)
    @Transactional
    public ProdutoResposta atualizar(Long id, ProdutoRequisicao dados) {
        Produto produto = buscarEntidade(id);
        produto.setNome(dados.nome().trim());
        produto.setPreco(dados.preco());
        produto.setEstoqueMinimo(dados.estoqueMinimo());
        produto.setCategoria(categoriaOuNull(dados.categoriaId()));
        return ProdutoResposta.de(produto);
    }

    public void excluir(Long id) {
        repositorio.delete(buscarEntidade(id));
    }

    @Transactional
    public ProdutoResposta entrada(Long id, int quantidade) {
        Produto produto = buscarEntidade(id);
        produto.darEntrada(quantidade);
        return ProdutoResposta.de(produto);
    }

    // Se não tiver estoque, darSaida lança RegraDeNegocioException
    // e o @Transactional desfaz tudo (rollback).
    @Transactional
    public ProdutoResposta saida(Long id, int quantidade) {
        Produto produto = buscarEntidade(id);
        produto.darSaida(quantidade);
        return ProdutoResposta.de(produto);
    }

    private Produto buscarEntidade(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto " + id + " não encontrado."));
    }

    private Categoria categoriaOuNull(Long categoriaId) {
        return (categoriaId == null) ? null : categoriaService.buscarEntidade(categoriaId);
    }
}
