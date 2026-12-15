package br.senai.mercadinho.servico;

import br.senai.mercadinho.dto.UsuarioRequisicao;
import br.senai.mercadinho.dto.UsuarioResposta;
import br.senai.mercadinho.erro.RecursoNaoEncontradoException;
import br.senai.mercadinho.erro.RegraDeNegocioException;
import br.senai.mercadinho.modelo.Usuario;
import br.senai.mercadinho.repositorio.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {
    private final UsuarioRepository repositorio;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repositorio, PasswordEncoder passwordEncoder) {
        this.repositorio = repositorio;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResposta> listar() {
        return repositorio.findAll().stream().map(UsuarioResposta::de).toList();
    }

    public UsuarioResposta criar(UsuarioRequisicao dados) {
        String email = dados.email().trim().toLowerCase();
        if (repositorio.existsByEmail(email)) {
            throw new RegraDeNegocioException("Já existe um usuário com o e-mail " + email + ".");
        }
        // A senha é guardada como hash BCrypt
        Usuario novo = new Usuario(dados.nome().trim(), email,
                passwordEncoder.encode(dados.senha()), dados.papel());
        return UsuarioResposta.de(repositorio.save(novo));
    }

    public UsuarioResposta meusDados(Usuario logado) {
        return UsuarioResposta.de(logado);
    }

    public void excluir(Long id, Usuario logado) {
        if (id.equals(logado.getId())) {
            throw new RegraDeNegocioException("Você não pode excluir o seu próprio usuário.");
        }
        if (!repositorio.existsById(id)) {
            throw new RecursoNaoEncontradoException("Usuário " + id + " não encontrado.");
        }
        repositorio.deleteById(id);
    }
}
