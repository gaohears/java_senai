package br.senai.mercadinho.controle;

import br.senai.mercadinho.dto.MovimentacaoRequisicao;
import br.senai.mercadinho.dto.ProdutoRequisicao;
import br.senai.mercadinho.dto.ProdutoResposta;
import br.senai.mercadinho.servico.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produtos")
@Tag(name = "3. Produtos", description = "Leitura e movimentação: qualquer usuário logado. Cadastro: ADMIN")
public class ProdutoController {
    private final ProdutoService servico;

    public ProdutoController(ProdutoService servico) {
        this.servico = servico;
    }

    @GetMapping
    @Operation(summary = "Listar produtos (com busca e paginação)",
            description = "Exemplo: /api/produtos?nome=arroz&page=0&size=10&sort=preco,desc")
    public Page<ProdutoResposta> listar(
            @Parameter(description = "Parte do nome") @RequestParam(required = false) String nome,
            @ParameterObject @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC) Pageable paginacao) {
        return servico.listar(nome, paginacao);
    }

    @GetMapping("/estoque-baixo")
    @Operation(summary = "Produtos abaixo do estoque mínimo")
    public List<ProdutoResposta> estoqueBaixo() {
        return servico.estoqueBaixo();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar produto por id")
    public ProdutoResposta buscar(@PathVariable Long id) {
        return servico.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar produto")
    public ProdutoResposta criar(@RequestBody @Valid ProdutoRequisicao dados) {
        return servico.criar(dados);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar produto", description = "A quantidade é ignorada aqui: use entrada/saída.")
    public ProdutoResposta atualizar(@PathVariable Long id, @RequestBody @Valid ProdutoRequisicao dados) {
        return servico.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir produto")
    public void excluir(@PathVariable Long id) {
        servico.excluir(id);
    }

    @PostMapping("/{id}/entrada")
    @Operation(summary = "Entrada de estoque (chegou mercadoria)")
    public ProdutoResposta entrada(@PathVariable Long id, @RequestBody @Valid MovimentacaoRequisicao dados) {
        return servico.entrada(id, dados.quantidade());
    }

    @PostMapping("/{id}/saida")
    @Operation(summary = "Saída de estoque (venda/perda)", description = "Devolve 422 se não houver estoque suficiente.")
    public ProdutoResposta saida(@PathVariable Long id, @RequestBody @Valid MovimentacaoRequisicao dados) {
        return servico.saida(id, dados.quantidade());
    }
}
