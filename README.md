# User Manager API

API REST de gerenciamento de usuários para um sistema compartilhado de restaurantes.

Oferece cadastro público, login com JWT, busca por nome, atualização de dados, troca de senha e exclusão de conta, com respostas de erro padronizadas em **RFC 7807 (ProblemDetail)**.

## Sumário

- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Pré-requisitos](#pré-requisitos)
- [Como executar com Docker Compose](#como-executar-com-docker-compose)
- [Documentação da API (Swagger)](#documentação-da-api-swagger)
- [Endpoints](#endpoints)
- [Autenticação](#autenticação)
- [Coleção Postman](#coleção-postman)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Executando sem Docker](#executando-sem-docker)
- [Convenções de commits](#convenções-de-commits)
- [Integrantes do grupo](#integrantes-do-grupo)

## Funcionalidades

- Cadastro, atualização e exclusão de usuários
- Troca de senha em endpoint exclusivo
- Atualização dos demais dados em endpoint distinto, de forma parcial (`PATCH`)
- Registro da data da última alteração
- Busca de usuários por nome, paginada
- E-mail e login únicos
- Login com validação de credenciais e emissão de JWT
- Senhas armazenadas com hash BCrypt
- Dois tipos de usuário: `CLIENTE` e `DONO_RESTAURANTE`
- Versionamento da API (`/api/v1`)
- Erros padronizados com `application/problem+json`

## Tecnologias

| Tecnologia | Uso |
| --- | --- |
| Java 21 | Linguagem |
| Spring Boot 4.1.2 | Framework |
| Spring Security + JWT | Autenticação e autorização |
| Spring Data JPA / Hibernate | Persistência |
| MySQL 8.0 | Banco de dados relacional |
| Spring Doc | Documentação Swagger/OpenAPI |
| Maven | Build |
| Docker e Docker Compose | Execução e orquestração |
| Postman | Testes da API |

## Pré-requisitos

- [Git](https://git-scm.com/)
- [Docker](https://docs.docker.com/get-docker/) com Docker Compose (já incluso no Docker Desktop)
- Portas `8080` (aplicação) livre; `3307` (MySQL), se o banco for publicado na máquina

Não é necessário ter Java nem Maven instalados: o build acontece dentro do Docker.

## Como executar com Docker Compose

1. Clone o repositório:

   ```bash
   git clone https://github.com/yamamotolucas/tech-challenge-fase1.git
   cd tech-challenge-fase1
   ```

2. Crie o arquivo de variáveis de ambiente a partir do exemplo:

   ```bash
   # Linux / macOS / Git Bash
   cp .env.example .env

   # Windows (cmd ou PowerShell)
   copy .env.example .env
   ```

3. (Opcional) Edite o `.env` e troque as senhas e o segredo JWT.

4. Construa a imagem e suba os serviços:

   ```bash
   docker compose up --build
   ```

5. Aguarde o log `Started UsermanagerApplication`. A API estará em `http://localhost:8080`.

### Variáveis de ambiente

| Variável | Descrição | Exemplo |
| --- | --- | --- |
| `DB_ROOT_PASSWORD` | Senha do usuário root do MySQL | `troque_a_senha_root` |
| `DB_NAME` | Nome do banco criado na inicialização | `tech_challenge_db` |
| `DB_USER` | Usuário da aplicação no MySQL | `admin` |
| `DB_PASSWORD` | Senha do usuário da aplicação | `troque_a_senha_do_usuario` |
| `JWT_SECRET` | Segredo de assinatura dos tokens (32+ caracteres) | `troque_por_um_segredo_longo` |

> O arquivo `.env` **não** é versionado. O `.env.example` traz apenas valores de exemplo.

### Comandos úteis

```bash
docker compose ps              # estado dos containers
docker compose logs -f app     # logs da aplicação
docker compose down            # para e remove os containers
docker compose down -v         # idem, e apaga o volume do banco (zera os dados)
```

### Sobre o Dockerfile

O `Dockerfile` usa **multi-stage build** com três estágios:

| Estágio | Função |
| --- | --- |
| `deps` | Baixa as dependências Maven (fica em cache enquanto o `pom.xml` não mudar) |
| `build` | Compila o código e gera o jar |
| `runtime` | Imagem final só com JRE e o jar, executada por usuário sem privilégios |

## Documentação da API (Swagger)

Com a aplicação rodando:

- **Swagger UI:** <http://localhost:8080/swagger-ui.html>
- **Especificação OpenAPI (JSON):** <http://localhost:8080/v3/api-docs>

Cada endpoint traz exemplos de requisição e de respostas de sucesso e de erro. Para chamar os endpoints protegidos pelo Swagger, use o botão **Authorize** e informe o token (sem o prefixo `Bearer`).

## Endpoints

Todos os endpoints ficam sob `/api/v1`.

| Método | Rota | Autenticação | Descrição |
| --- | --- | --- | --- |
| `POST` | `/api/v1/usuario` | Pública | Cadastra um usuário (perfil `CLIENTE`) |
| `POST` | `/api/v1/auth/login` | Pública | Valida login e senha e devolve o JWT |
| `GET` | `/api/v1/usuario?nome=` | Bearer | Busca usuários por nome (paginada) |
| `PATCH` | `/api/v1/usuario` | Bearer | Atualiza parcialmente os dados do usuário logado |
| `PATCH` | `/api/v1/usuario/senha` | Bearer | Troca a senha do usuário logado |
| `DELETE` | `/api/v1/usuario` | Bearer | Exclui a conta do usuário logado |



### Erros (ProblemDetail)

Os erros seguem a RFC 7807, com `Content-Type: application/problem+json`:

```json
{
  "type": "http://localhost:8080/erros/email-duplicado",
  "title": "Email já cadastrado",
  "status": 409,
  "detail": "Este email já está em uso.",
  "instance": "/api/v1/usuario"
}
```

| Status | Tipos (`type`) |
| --- | --- |
| 400 | `validacao`, `senha-atual-incorreta`, `senha-igual-atual` |
| 401 | `credenciais-invalidas`, `nao-autenticado`, `sessao-invalida` |
| 403 | `acesso-negado` |
| 404 | `usuario-nao-encontrado` |
| 409 | `email-duplicado`, `login-duplicado` |
| 500 | `erro-interno` |

## Autenticação

A API usa **JWT**. O cadastro e o login são **públicos**, então não há usuário pré-cadastrado nem credenciais fixas:

1. Crie um usuário em `POST /api/v1/usuario`. O cadastro público cria sempre o perfil `CLIENTE`; o corpo da requisição não aceita campo de perfil ou permissão.
2. Faça login em `POST /api/v1/auth/login` e copie o `token`.
3. Envie o token no cabeçalho `Authorization: Bearer <token>`.

O usuário `CLIENTE` tem acesso a todos os endpoints protegidos até o momento.

> O token é gerado a partir do login do usuário. Se o login for alterado, o token atual deixa de valer e é preciso fazer login novamente.

## Coleção Postman

A pasta [`postman/`](postman/) contém:

| Arquivo | Descrição |
| --- | --- |
| Coleção de testes | Cenários de sucesso e de erro com testes automatizados (status code, `type` do ProblemDetail) |
| Environment | Variável `baseUrl` (`http://localhost:8080`) |

Como usar:

1. No Postman, clique em **Import** e selecione os arquivos da pasta `postman/`.
2. Selecione o environment **User Manager - Local**.
3. Com a aplicação rodando, execute a coleção de testes pelo **Collection Runner** (clique com o botão direito na coleção, **Run collection**). As pastas devem rodar na ordem.


## Estrutura do projeto

```text
.
├── src/
│   └── main/
│       ├── java/br/com/fiap/usermanager/
│       │   ├── controller/     # Endpoints REST
│       │   ├── service/        # Regras de negócio
│       │   ├── repository/     # Acesso a dados (Spring Data JPA)
│       │   ├── entity/         # Entidades JPA
│       │   ├── dto/            # Requests e responses
│       │   ├── validadores/    # Regras de unicidade (e-mail e login)
│       │   ├── security/       # JWT e Spring Security
│       │   ├── exception/      # Erros e tratamento de erros (ProblemDetail)
│       │   ├── openapi/        # Configuração e interfaces de documentação Swagger
│       │   └── UsermanagerApplication.java
│       └── resources/
│           └── application.properties
├── postman/                    # Coleções e environment do Postman
├── Dockerfile                  # Build multi-stage
├── docker-compose.yml          # Aplicação + MySQL
├── .env.example                # Variáveis de ambiente (exemplo)
├── .gitignore
└── README.md
```

## Convenções de commits

O histórico segue o padrão [Conventional Commits](https://www.conventionalcommits.org/pt-br/), no imperativo e com até 72 caracteres no assunto (`feat:`, `fix:`, `docs:`, `test:`, `chore:`, `refactor:`). A branch `main` é a versão estável, e as alterações entram por Pull Requests.

## Integrantes do grupo

| Nome | RM | GitHub |
| --- | --- | --- |
| Lucas Yamamoto | RM379318 | yamamotolucas |
