package br.senai.mercadinho.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Configura a página do Swagger (http://localhost:8080/swagger-ui.html)
// e o botão "Authorize", onde você cola o token JWT.
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI documentacao() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Mercadinho")
                        .version("1.0.0")
                        .description("""
                                API REST de estoque do mercadinho.

                                **Como testar:**
                                1. Em *Autenticação*, use `POST /api/auth/login` com o e-mail e senha do administrador.
                                2. Copie o valor de `token` da resposta.
                                3. Clique em **Authorize** (cadeado no topo), cole o token e confirme.
                                4. Pronto: as outras rotas passam a funcionar.
                                """))
                .components(new Components().addSecuritySchemes("jwt",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("jwt"));
    }
}
