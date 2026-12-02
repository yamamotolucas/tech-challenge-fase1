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
                        .addResponses("NaoAutenticado", problema("Token ausente, inválido ou expirado", """
                                {
                                  "type": "http://localhost:8080/erros/nao-autenticado",
                                  "title": "Não autenticado",
                                  "status": 401,
                                  "detail": "Autenticação necessária para acessar este recurso.",
                                  "instance": "/api/v1/usuario"
                                }"""))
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

    private ApiResponse problema(String descricao, String exemplo) {
        MediaType mediaType = new MediaType()
                .schema(new ObjectSchema())
                .addExamples("exemplo", new Example().value(exemplo));
        return new ApiResponse()
                .description(descricao)
                .content(new Content().addMediaType("application/problem+json", mediaType));
    }
}