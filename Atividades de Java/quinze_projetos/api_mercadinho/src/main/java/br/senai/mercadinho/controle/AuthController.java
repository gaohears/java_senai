package br.senai.mercadinho.controle;

import br.senai.mercadinho.dto.LoginRequisicao;
import br.senai.mercadinho.dto.TokenResposta;
import br.senai.mercadinho.dto.UsuarioResposta;
import br.senai.mercadinho.modelo.Usuario;
import br.senai.mercadinho.servico.AuthService;
import br.senai.mercadinho.servico.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

// @RestController: cada método responde a uma URL e devolve JSON.
@RestController
@RequestMapping("/api/auth")
@Tag(name = "1. Autenticação", description = "Login e dados do usuário logado")
public class AuthController {
    private final AuthService authService;
    private final UsuarioService usuarioService;

    public AuthController(AuthService authService, UsuarioService usuarioService) {
        this.authService = authService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    @SecurityRequirements   // no Swagger: esta rota não precisa de token
    @Operation(summary = "Fazer login",
            description = "Devolve o token JWT. Copie o token e clique em \"Authorize\" no topo da página.")
    public TokenResposta login(@RequestBody @Valid LoginRequisicao dados) {
        return authService.login(dados);
    }

    // @AuthenticationPrincipal: o Spring entrega o usuário que o JwtFiltro identificou
    @GetMapping("/eu")
    @Operation(summary = "Ver meus dados", description = "Mostra quem é o dono do token enviado.")
    public UsuarioResposta eu(@AuthenticationPrincipal Usuario logado) {
        return usuarioService.meusDados(logado);
    }
}
