package br.senai.mercadinho.controle;

import br.senai.mercadinho.dto.UsuarioRequisicao;
import br.senai.mercadinho.dto.UsuarioResposta;
import br.senai.mercadinho.modelo.Usuario;
import br.senai.mercadinho.servico.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "4. Usuários", description = "Somente ADMIN")
public class UsuarioController {
    private final UsuarioService servico;

    public UsuarioController(UsuarioService servico) {
        this.servico = servico;
    }

    @GetMapping
    @Operation(summary = "Listar usuários")
    public List<UsuarioResposta> listar() {
        return servico.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)   // 201 Created
    @Operation(summary = "Criar usuário", description = "Papel: ADMIN ou FUNCIONARIO. Senha com no mínimo 8 caracteres.")
    public UsuarioResposta criar(@RequestBody @Valid UsuarioRequisicao dados) {
        return servico.criar(dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)   // 204: deu certo, sem corpo na resposta
    @Operation(summary = "Excluir usuário")
    public void excluir(@PathVariable Long id, @AuthenticationPrincipal Usuario logado) {
        servico.excluir(id, logado);
    }
}
