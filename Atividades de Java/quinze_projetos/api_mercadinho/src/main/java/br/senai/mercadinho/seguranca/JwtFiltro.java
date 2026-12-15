package br.senai.mercadinho.seguranca;

import br.senai.mercadinho.repositorio.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// FILTRO: roda ANTES de cada requisição chegar no controller.
// Ele olha o cabeçalho  "Authorization: Bearer <token>",
// valida o token e, se estiver ok, avisa o Spring "este usuário está logado".
@Component
public class JwtFiltro extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    // INJEÇÃO DE DEPENDÊNCIA: o Spring cria os objetos e passa pelo construtor
    public JwtFiltro(JwtService jwtService, UsuarioRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta,
                                    FilterChain cadeia) throws ServletException, IOException {
        String cabecalho = requisicao.getHeader("Authorization");

        if (cabecalho != null && cabecalho.startsWith("Bearer ")) {
            String token = cabecalho.substring(7);
            String email = jwtService.validarEObterEmail(token);

            // Busca o usuário no banco: se ele foi excluído, o token para de valer
            if (email != null) {
                usuarioRepository.findByEmail(email).ifPresent(usuario -> {
                    var autenticacao = new UsernamePasswordAuthenticationToken(
                            usuario, null, usuario.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(autenticacao);
                });
            }
        }
        // Sem token (ou token inválido) a requisição segue "anônima":
        // o SecurityConfig decide se ela pode passar ou recebe 401.
        cadeia.doFilter(requisicao, resposta);
    }
}
