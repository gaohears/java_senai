package br.senai.mercadinho.servico;

import br.senai.mercadinho.dto.CategoriaRequisicao;
import br.senai.mercadinho.dto.CategoriaResposta;
import br.senai.mercadinho.erro.RecursoNaoEncontradoException;
import br.senai.mercadinho.erro.RegraDeNegocioException;
import br.senai.mercadinho.modelo.Categoria;
import br.senai.mercadinho.repositorio.CategoriaRepository;
import br.senai.mercadinho.repositorio.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {
    private final CategoriaRepository repositorio;
    private final ProdutoRepository produtoRepository;

    public CategoriaService(CategoriaRepository repositorio, ProdutoRepository produtoRepository) {
        this.repositorio = repositorio;
        this.produtoRepository = produtoRepository;
    }

    public List<CategoriaResposta> listar() {
        return repositorio.findAllByOrderByNomeAsc().stream().map(CategoriaResposta::de).toList();
    }

    public CategoriaResposta buscar(Long id) {
        return CategoriaResposta.de(buscarEntidade(id));
    }

    public CategoriaResposta criar(CategoriaRequisicao dados) {
        String nome = dados.nome().trim();
        if (repositorio.existsByNomeIgnoreCase(nome)) {
            throw new RegraDeNegocioException("Já existe a categoria \"" + nome + "\".");
        }
        return CategoriaResposta.de(repositorio.save(new Categoria(nome)));
    }

    // @Transactional: tudo dentro do método acontece numa transação.
    // Ao terminar, o Hibernate percebe que o objeto mudou e faz o UPDATE sozinho.
    @Transactional
    public CategoriaResposta atualizar(Long id, CategoriaRequisicao dados) {
        Categoria categoria = buscarEntidade(id);
        String nome = dados.nome().trim();
        if (!categoria.getNome().equalsIgnoreCase(nome) && repositorio.existsByNomeIgnoreCase(nome)) {
            throw new RegraDeNegocioException("Já existe a categoria \"" + nome + "\".");
        }
        categoria.setNome(nome);
        return CategoriaResposta.de(categoria);
    }

    public void excluir(Long id) {
        buscarEntidade(id);
        long produtos = produtoRepository.countByCategoriaId(id);
        if (produtos > 0) {
            throw new RegraDeNegocioException("A categoria tem " + produtos
                    + " produto(s). Mude a categoria deles antes de excluir.");
        }
        repositorio.deleteById(id);
    }

    // Usado também pelo ProdutoService
    public Categoria buscarEntidade(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria " + id + " não encontrada."));
    }
}
