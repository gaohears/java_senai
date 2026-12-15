package br.senai.mercadinho.repositorio;

import br.senai.mercadinho.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Um "Repository" do Spring Data é só uma INTERFACE: você não escreve o SQL nem a classe.
// O Spring gera tudo a partir do NOME do método:
//   findByEmail(email)  ->  SELECT * FROM usuarios WHERE email = ?
// E já vêm prontos: save, findById, findAll, deleteById, existsById, count...
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
}
