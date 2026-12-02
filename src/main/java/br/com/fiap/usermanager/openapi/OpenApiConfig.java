package br.com.fiap.usermanager.openapi;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class OpenApiConfig {

    public static final String BEARER = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("User Manager API")
                        .version("1.0.0")
                        .description("""
                                API de gerenciamento de usuários com autenticação JWT.

                                **Como autenticar:** faça login em `POST /api/v1/auth/login`, \
                                copie o token e clique em **Authorize**.

                                **Perfis (roles):** CLIENTE e DONO_RESTAURANTE. \
                                Os endpoints protegidos indicam os perfis aceitos na descrição.

                                **Erros:** seguem o padrão RFC 7807 (`application/problem+json`)."""))
                .components(new Components()
                        .addSecuritySchemes(BEARER, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Informe apenas o token, sem o prefixo 'Bearer'."))
                        .addResponses("Validacao", problema("Dados inválidos", """
                                {
                                  "type": "http://localhost:8080/erros/validacao",
                                  "title": "Erro de validação",
                                  "status": 400,
                                  "detail": "Um ou mais campos possuem valores inválidos.",
                                  "instance": "/api/v1/usuario",
                                  "errors": { "email": "Informe um e-mail válido." }
                                }"""))
                        .addResponses("NaoAutenticado", problema(
                                "Token ausente, inválido ou sessão inválida",
                                exemplosNaoAutenticado()))
                        .addResponses("Conflito", problema(
                                "Email ou login já cadastrado",
                                exemplosConflito()))
                        .addResponses("AcessoNegado", problema("Perfil sem permissão para o recurso", """
                                {
                                  "type": "http://localhost:8080/erros/acesso-negado",
                                  "title": "Acesso negado",
                                  "status": 403,
                                  "detail": "Você não possui permissão para acessar este recurso.",
                                  "instance": "/api/v1/usuario"
                                }"""))
                        .addResponses("ErroInterno", problema("Erro inesperado no servidor", """
                                {
                                  "type": "http://localhost:8080/erros/erro-interno",
                                  "title": "Erro interno",
                                  "status": 500,
                                  "detail": "Ocorreu um erro inesperado. Tente novamente mais tarde.",
                                  "instance": "/api/v1/usuario"
                                }""")));
    }

    private Map<String, String> exemplosNaoAutenticado() {
        Map<String, String> exemplos = new LinkedHashMap<>();
        exemplos.put("Não autenticado (sem token ou token inválido)", """
                {
                  "type": "http://localhost:8080/erros/nao-autenticado",
                  "title": "Não autenticado",
                  "status": 401,
                  "detail": "Autenticação necessária para acessar este recurso.",
                  "instance": "/api/v1/usuario"
                }""");
        exemplos.put("Sessão inválida (usuário do token não existe mais)", """
                {
                  "type": "http://localhost:8080/erros/sessao-invalida",
                  "title": "Sessão inválida",
                  "status": 401,
                  "detail": "Sua sessão é inválida ou expirou. Faça login novamente.",
                  "instance": "/api/v1/usuario"
                }""");
        return exemplos;
    }

    private Map<String, String> exemplosConflito() {
        Map<String, String> exemplos = new LinkedHashMap<>();
        exemplos.put("Email duplicado", """
                {
                  "type": "http://localhost:8080/erros/email-duplicado",
                  "title": "Email já cadastrado",
                  "status": 409,
                  "detail": "Este email já está em uso.",
                  "instance": "/api/v1/usuario"
                }""");
        exemplos.put("Login duplicado", """
                {
                  "type": "http://localhost:8080/erros/login-duplicado",
                  "title": "Login já cadastrado",
                  "status": 409,
                  "detail": "Este login já está em uso.",
                  "instance": "/api/v1/usuario"
                }""");
        return exemplos;
    }

    private ApiResponse problema(String descricao, String exemplo) {
        return problema(descricao, Map.of("exemplo", exemplo));
    }

    private ApiResponse problema(String descricao, Map<String, String> exemplos) {
        MediaType mediaType = new MediaType().schema(new ObjectSchema());
        exemplos.forEach((nome, json) -> mediaType.addExamples(nome, new Example().value(json)));
        return new ApiResponse()
                .description(descricao)
                .content(new Content().addMediaType("application/problem+json", mediaType));
    }
}