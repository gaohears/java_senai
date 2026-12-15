package br.senai.mercadinho.servico;

import br.senai.mercadinho.dto.LoginRequisicao;
import br.senai.mercadinho.dto.TokenResposta;
import br.senai.mercadinho.erro.LoginInvalidoException;
import br.senai.mercadinho.modelo.Usuario;
import br.senai.mercadinho.repositorio.UsuarioRepository;
import br.senai.mercadinho.seguranca.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// @Service: classe de REGRAS DE NEGÓCIO. O controller só recebe a requisição
// e chama o service; o service decide o que fazer e usa o repository.
@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public TokenResposta login(LoginRequisicao dados) {
        Usuario usuario = usuarioRepository.findByEmail(dados.email())
                .orElseThrow(LoginInvalidoException::new);

        // Compara a senha digitada com o hash BCrypt guardado no banco
        if (!passwordEncoder.matches(dados.senha(), usuario.getPassword())) {
            // Mesma mensagem para e-mail errado e senha errada:
            // assim ninguém descobre quais e-mails existem no sistema
            throw new LoginInvalidoException();
        }

        String token = jwtService.gerarToken(usuario);
        return new TokenResposta(token, "Bearer", jwtService.getExpiracaoMinutos(),
                usuario.getNome(), usuario.getPapel().name());
    }
}
