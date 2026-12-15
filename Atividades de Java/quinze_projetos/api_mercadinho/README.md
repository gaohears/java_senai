# API Mercadinho

API REST de controle de estoque feita com **Spring Boot 4**, com:

- **Autenticação JWT** com dois papéis: `ADMIN` e `FUNCIONARIO`
- **Banco relacional MySQL** com JPA/Hibernate
- **Documentação Swagger** (OpenAPI)
- **Docker** (API + MySQL com `docker compose`)

## Como rodar

Antes de tudo, copie `.env.exemplo` para `.env` e troque as senhas.

### Opção 1: com Docker (recomendado)

```
docker compose up --build
```

Esse comando sobe um MySQL próprio (na porta 3307 do seu PC) e a API (na porta 8080).
Não precisa ter Java nem MySQL instalados.

### Opção 2: sem Docker (MySQL instalado no PC)

1. Copie `setup-local.sql.exemplo` para `setup-local.sql`, coloque a mesma senha do `DB_SENHA` e rode no MySQL como root.
2. Dê dois cliques em `rodar-local.bat` (ou rode `mvnw.cmd spring-boot:run` com as variáveis do `.env`).

O Maven não precisa estar instalado: o `mvnw.cmd` baixa sozinho.

## Testando

Abra **http://localhost:8080/swagger-ui.html**

1. `POST /api/auth/login` com `ADMIN_EMAIL` e `ADMIN_SENHA` do `.env`
2. Copie o `token` da resposta
3. Clique em **Authorize** e cole o token
4. Teste as outras rotas

## Rotas

| Método | Rota | Quem pode |
|---|---|---|
| POST | `/api/auth/login` | Público |
| GET | `/api/auth/eu` | Logado |
| GET | `/api/produtos?nome=&page=&size=&sort=` | Logado |
| GET | `/api/produtos/{id}` | Logado |
| GET | `/api/produtos/estoque-baixo` | Logado |
| POST | `/api/produtos/{id}/entrada` | Logado |
| POST | `/api/produtos/{id}/saida` | Logado |
| POST / PUT / DELETE | `/api/produtos`, `/api/produtos/{id}` | ADMIN |
| GET | `/api/categorias`, `/api/categorias/{id}` | Logado |
| POST / PUT / DELETE | `/api/categorias`, `/api/categorias/{id}` | ADMIN |
| GET / POST / DELETE | `/api/usuarios`, `/api/usuarios/{id}` | ADMIN |

## Códigos de resposta

| Código | Quando |
|---|---|
| 200 / 201 / 204 | Deu certo (201 = criado, 204 = excluído) |
| 400 | Dados inválidos (lista os campos com erro) |
| 401 | Sem token, token inválido/expirado, ou login errado |
| 403 | Logado, mas sem permissão (ex.: FUNCIONARIO tentando excluir) |
| 404 | Não encontrado |
| 422 | Regra de negócio (ex.: estoque insuficiente, categoria com produtos) |

## Estrutura

```
src/main/java/br/senai/mercadinho/
├── modelo/       Entidades JPA (viram tabelas): Usuario, Categoria, Produto
├── repositorio/  Interfaces Spring Data (consultas ao banco)
├── dto/          Formato do JSON de entrada e saída (records)
├── servico/      Regras de negócio
├── controle/     Rotas REST (@RestController)
├── seguranca/    JWT (gerar/validar token, filtro) e regras de acesso
├── config/       Swagger e dados iniciais
└── erro/         Exceções e tratamento padronizado de erros
```
