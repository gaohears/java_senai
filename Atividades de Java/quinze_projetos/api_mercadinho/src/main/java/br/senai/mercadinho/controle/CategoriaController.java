package br.senai.mercadinho.controle;

import br.senai.mercadinho.dto.CategoriaRequisicao;
import br.senai.mercadinho.dto.CategoriaResposta;
import br.senai.mercadinho.servico.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// CRUD completo de categorias:
//   GET    /api/categorias        -> listar
//   GET    /api/categorias/{id}   -> buscar uma
//   POST   /api/categorias        -> criar        (ADMIN)
//   PUT    /api/categorias/{id}   -> atualizar    (ADMIN)
//   DELETE /api/categorias/{id}   -> excluir      (ADMIN)
@RestController
@RequestMapping("/api/categorias")
@Tag(name = "2. Categorias", description = "Leitura: qualquer usuário logado. Alterações: ADMIN")
public class CategoriaController {
    private final CategoriaService servico;

    public CategoriaController(CategoriaService servico) {
        this.servico = servico;
    }

    @GetMapping
    @Operation(summary = "Listar categorias")
    public List<CategoriaResposta> listar() {
        return servico.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar categoria por id")
    public CategoriaResposta buscar(@PathVariable Long id) {
        return servico.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar categoria")
    public CategoriaResposta criar(@RequestBody @Valid CategoriaRequisicao dados) {
        return servico.criar(dados);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Renomear categoria")
    public CategoriaResposta atualizar(@PathVariable Long id, @RequestBody @Valid CategoriaRequisicao dados) {
        return servico.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir categoria", description = "Só exclui se não houver produtos nela.")
    public void excluir(@PathVariable Long id) {
        servico.excluir(id);
    }
}
