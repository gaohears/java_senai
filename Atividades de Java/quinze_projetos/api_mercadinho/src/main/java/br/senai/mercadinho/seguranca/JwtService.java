package br.senai.mercadinho.seguranca;

import br.senai.mercadinho.modelo.Usuario;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

// Gera e valida os tokens JWT.
//
// Um JWT tem 3 partes separadas por ponto:  cabeçalho.dados.assinatura
// Os "dados" (claims) dizem quem é o usuário e até quando o token vale.
// A ASSINATURA é feita com o segredo do servidor: se alguém mudar os dados,
// a assinatura não bate mais e o token é recusado.
@Service
public class JwtService {
    private final SecretKey chave;
    private final long expiracaoMinutos;

    // @Value lê do application.properties (que lê das variáveis de ambiente)
    public JwtService(@Value("${jwt.segredo}") String segredo,
                      @Value("${jwt.expiracao-minutos}") long expiracaoMinutos) {
        if (segredo == null || segredo.length() < 32) {
            throw new IllegalStateException(
                    "Configure a variável JWT_SEGREDO com pelo menos 32 caracteres.");
        }
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.expiracaoMinutos = expiracaoMinutos;
    }

    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        return Jwts.builder()
                .subject(usuario.getEmail())                 // quem é
                .claim("nome", usuario.getNome())
                .claim("papel", usuario.getPapel().name())
                .issuedAt(Date.from(agora))                  // quando foi criado
                .expiration(Date.from(agora.plus(expiracaoMinutos, ChronoUnit.MINUTES)))  // até quando vale
                .signWith(chave)                             // assina
                .compact();
    }

    // Devolve o e-mail de dentro do token, ou null se o token for inválido/expirado
    public String validarEObterEmail(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(chave)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public long getExpiracaoMinutos() {
        return expiracaoMinutos;
    }
}
