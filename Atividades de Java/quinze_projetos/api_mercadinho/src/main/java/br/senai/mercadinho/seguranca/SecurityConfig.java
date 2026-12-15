package br.senai.mercadinho.seguranca;

import br.senai.mercadinho.repositorio.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.time.LocalDateTime;

// Aqui ficam as REGRAS de acesso: quem pode chamar cada rota.
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain regras(HttpSecurity http, JwtFiltro jwtFiltro) throws Exception {
        http
            // API REST com token não usa cookie de sessão, então CSRF não se aplica
            .csrf(csrf -> csrf.disable())
            // STATELESS: o servidor não guarda sessão; cada requisição traz o token
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(regra -> regra
                // Públicas: login e documentação
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/error").permitAll()

                // Só ADMIN: gerenciar usuários e alterar cadastros
                .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/categorias/**", "/api/produtos").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/categorias/**", "/api/produtos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/categorias/**", "/api/produtos/**").hasRole("ADMIN")

                // Qualquer usuário logado: consultar e movimentar estoque
                .anyRequest().authenticated())
            // Sem token ou token inválido -> 401; logado mas sem permissão -> 403
            .exceptionHandling(erro -> erro
                .authenticationEntryPoint((req, resp, ex) ->
                        escreverErro(resp, 401, "Não autenticado", "Faça login e envie o token no cabeçalho Authorization."))
                .accessDeniedHandler((req, resp, ex) ->
                        escreverErro(resp, 403, "Acesso negado", "Seu usuário não tem permissão para esta ação.")))
            // Coloca o nosso filtro JWT antes do filtro padrão de login
            .addFilterBefore(jwtFiltro, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // BCrypt: transforma a senha num hash que não dá para "desfazer".
    // No login, o BCrypt compara a senha digitada com o hash guardado.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Diz ao Spring como achar um usuário pelo login (e-mail).
    // Sem isso, o Spring Boot criaria um usuário "user" com senha aleatória.
    @Bean
    public UserDetailsService usuarios(UsuarioRepository repositorio) {
        return email -> repositorio.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
    }

    // Escreve o erro no mesmo formato JSON do TratadorDeErros
    private static void escreverErro(jakarta.servlet.http.HttpServletResponse resposta,
                                     int status, String erro, String mensagem) throws java.io.IOException {
        resposta.setStatus(status);
        resposta.setContentType("application/json;charset=UTF-8");
        resposta.getWriter().write(String.format(
                "{\"status\":%d,\"erro\":\"%s\",\"mensagem\":\"%s\",\"detalhes\":[],\"momento\":\"%s\"}",
                status, erro, mensagem, LocalDateTime.now()));
    }
}
