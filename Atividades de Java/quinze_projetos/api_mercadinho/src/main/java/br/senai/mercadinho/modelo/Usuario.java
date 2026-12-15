package br.senai.mercadinho.modelo;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

// @Entity: esta classe vira uma tabela no banco (o Hibernate cria sozinho).
// implements UserDetails: o Spring Security sabe "ler" este usuário.
@Entity
@Table(name = "usuarios")
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // AUTO_INCREMENT
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    // Guardamos o HASH da senha (BCrypt), nunca a senha em texto
    @Column(nullable = false)
    private String senha;

    @Enumerated(EnumType.STRING)   // grava "ADMIN" em vez de 0
    @Column(nullable = false, length = 20)
    private Papel papel;

    protected Usuario() {
        // construtor vazio exigido pelo JPA
    }

    public Usuario(String nome, String email, String senhaCriptografada, Papel papel) {
        this.nome = nome;
        this.email = email;
        this.senha = senhaCriptografada;
        this.papel = papel;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public Papel getPapel() { return papel; }

    // ----- Métodos exigidos pelo UserDetails -----

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // O Spring usa o prefixo "ROLE_" para papéis: hasRole("ADMIN") procura "ROLE_ADMIN"
        return List.of(new SimpleGrantedAuthority("ROLE_" + papel.name()));
    }

    @Override
    public String getPassword() {
        return senha;
    }

    @Override
    public String getUsername() {
        return email;   // o login é feito pelo e-mail
    }
}
