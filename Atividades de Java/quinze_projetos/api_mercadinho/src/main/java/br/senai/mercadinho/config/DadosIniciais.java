package br.senai.mercadinho.config;

import br.senai.mercadinho.modelo.Categoria;
import br.senai.mercadinho.modelo.Papel;
import br.senai.mercadinho.modelo.Produto;
import br.senai.mercadinho.modelo.Usuario;
import br.senai.mercadinho.repositorio.CategoriaRepository;
import br.senai.mercadinho.repositorio.ProdutoRepository;
import br.senai.mercadinho.repositorio.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

// CommandLineRunner: roda uma vez quando a API sobe.
// Se o banco estiver vazio, cria o administrador e alguns produtos de exemplo.
@Component
public class DadosIniciais implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DadosIniciais.class);

    private final UsuarioRepository usuarios;
    private final CategoriaRepository categorias;
    private final ProdutoRepository produtos;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminSenha;

    public DadosIniciais(UsuarioRepository usuarios, CategoriaRepository categorias, ProdutoRepository produtos,
                         PasswordEncoder passwordEncoder,
                         @Value("${app.admin.email}") String adminEmail,
                         @Value("${app.admin.senha}") String adminSenha) {
        this.usuarios = usuarios;
        this.categorias = categorias;
        this.produtos = produtos;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminSenha = adminSenha;
    }

    @Override
    public void run(String... args) {
        if (usuarios.count() == 0) {
            if (adminSenha == null || adminSenha.length() < 8) {
                throw new IllegalStateException(
                        "Configure a variável ADMIN_SENHA (mínimo 8 caracteres) para criar o primeiro administrador.");
            }
            usuarios.save(new Usuario("Administrador", adminEmail.toLowerCase(),
                    passwordEncoder.encode(adminSenha), Papel.ADMIN));
            log.info("Usuário administrador criado: {}", adminEmail);
        }

        if (categorias.count() == 0) {
            Categoria bebidas = categorias.save(new Categoria("Bebidas"));
            Categoria mercearia = categorias.save(new Categoria("Mercearia"));
            Categoria limpeza = categorias.save(new Categoria("Limpeza"));

            produtos.save(new Produto("Refrigerante 2L", new BigDecimal("9.99"), 24, 10, bebidas));
            produtos.save(new Produto("Água mineral 500ml", new BigDecimal("2.50"), 5, 12, bebidas));
            produtos.save(new Produto("Arroz 5kg", new BigDecimal("27.90"), 15, 5, mercearia));
            produtos.save(new Produto("Feijão 1kg", new BigDecimal("8.49"), 3, 6, mercearia));
            produtos.save(new Produto("Detergente 500ml", new BigDecimal("2.99"), 30, 10, limpeza));
            log.info("Categorias e produtos de exemplo criados.");
        }
    }
}
