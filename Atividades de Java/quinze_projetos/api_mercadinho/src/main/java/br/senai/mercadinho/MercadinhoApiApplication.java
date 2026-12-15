package br.senai.mercadinho;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

// Ponto de partida. @SpringBootApplication liga a "mágica" do Spring:
// ele procura as classes com @RestController, @Service, @Entity... e monta tudo.
// VIA_DTO: as páginas (Page) saem num JSON estável: { "content": [...], "page": {...} }
@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class MercadinhoApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(MercadinhoApiApplication.class, args);
    }
}
