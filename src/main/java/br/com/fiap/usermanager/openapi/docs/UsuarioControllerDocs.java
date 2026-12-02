package br.com.fiap.usermanager.openapi.docs;

import br.com.fiap.usermanager.dto.user.AtualizarSenhaRequest;
import br.com.fiap.usermanager.dto.user.UsuarioCreateRequest;
import br.com.fiap.usermanager.dto.user.UsuarioPatchRequest;
import br.com.fiap.usermanager.dto.user.UsuarioResponse;
import br.com.fiap.usermanager.entity.Usuario;
import br.com.fiap.usermanager.openapi.OpenApiConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

@Tag(name = "Usuários", description = "Cadastro, consulta, atualização e exclusão de usuários")
public interface UsuarioControllerDocs {

    @Operation(
            summary = "Cadastra um usuário",
            description = "Endpoint público. O usuário é criado com o perfil CLIENTE."
    )
    @ApiResponse(responseCode = "201", description = "Usuário criado",
            content = @Content(mediaType = "application/json",
                    examples = @ExampleObject(value = EXEMPLO_USUARIO)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(mediaType = "application/problem+json",
                    examples = @ExampleObject(value = """
                            {
                              "type": "http://localhost:8080/erros/validacao",
                              "title": "Erro de validação",
                              "status": 400,
                              "detail": "Um ou mais campos possuem valores inválidos.",
                              "instance": "/api/v1/usuario",
                              "errors": {
                                "nome": "O nome deve ter entre 3 e 100 caracteres.",
                                "senha": "A senha deve ter entre 8 e 72 caracteres."
                              }
                            }""")))
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/ErroInterno")
    ResponseEntity<UsuarioResponse> create(UsuarioCreateRequest request);

    @Operation(
            summary = "Busca usuários por nome",
            description = "Busca paginada, parcial e sem diferenciar maiúsculas. "
                    + "**Perfis:** CLIENTE, DONO_RESTAURANTE.",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Página de usuários encontrados",
            content = @Content(mediaType = "application/json",
                    examples = @ExampleObject(value = EXEMPLO_PAGINA)))
    @ApiResponse(responseCode = "400", description = "Parâmetro 'nome' ausente",
            content = @Content(mediaType = "application/problem+json",
                    examples = @ExampleObject(value = """
                            {
                              "type": "http://localhost:8080/erros/validacao",
                              "title": "Erro de validação",
                              "status": 400,
                              "detail": "O parâmetro 'nome' é obrigatório.",
                              "instance": "/api/v1/usuario"
                            }""")))
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/AcessoNegado")
    @ApiResponse(responseCode = "404", description = "Nenhum usuário encontrado com o nome informado",
            content = @Content(mediaType = "application/problem+json",
                    examples = @ExampleObject(value = """
                            {
                              "type": "http://localhost:8080/erros/usuario-nao-encontrado",
                              "title": "Usuário não encontrado",
                              "status": 404,
                              "detail": "Nenhum usuário encontrado com os dados informados.",
                              "instance": "/api/v1/usuario"
                            }""")))
    @ApiResponse(responseCode = "500", ref = "#/components/responses/ErroInterno")
    ResponseEntity<Page<UsuarioResponse>> buscarPorNome(
            @Parameter(description = "Nome (ou parte dele)", example = "lucas") String nome,
            Pageable pageable
    );

    @Operation(
            summary = "Atualiza a senha do usuário logado",
            description = "Exige a senha atual. **Perfis:** CLIENTE, DONO_RESTAURANTE.",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER)
    )
    @ApiResponse(responseCode = "204", description = "Senha atualizada, sem corpo")
    @ApiResponse(responseCode = "400", description = "Dados inválidos, senha atual incorreta ou nova senha igual à atual",
            content = @Content(mediaType = "application/problem+json",
                    examples = {
                            @ExampleObject(name = "Senha atual incorreta", value = """
                                    {
                                      "type": "http://localhost:8080/erros/senha-atual-incorreta",
                                      "title": "Senha atual incorreta",
                                      "status": 400,
                                      "detail": "A senha atual informada está incorreta.",
                                      "instance": "/api/v1/usuario/senha"
                                    }"""),
                            @ExampleObject(name = "Nova senha igual à atual", value = """
                                    {
                                      "type": "http://localhost:8080/erros/senha-igual-atual",
                                      "title": "Senha inválida",
                                      "status": 400,
                                      "detail": "A nova senha deve ser diferente da atual.",
                                      "instance": "/api/v1/usuario/senha"
                                    }"""),
                            @ExampleObject(name = "Confirmação diferente", value = """
                                    {
                                      "type": "http://localhost:8080/erros/validacao",
                                      "title": "Erro de validação",
                                      "status": 400,
                                      "detail": "Um ou mais campos possuem valores inválidos.",
                                      "instance": "/api/v1/usuario/senha",
                                      "errors": { "senhasConferem": "A confirmação deve ser igual à nova senha." }
                                    }""")
                    }))
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/AcessoNegado")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/ErroInterno")
    ResponseEntity<Void> atualizarSenha(
            @Parameter(hidden = true) Usuario usuario,
            AtualizarSenhaRequest request
    );

    @Operation(
            summary = "Atualiza parcialmente os dados do usuário logado",
            description = "Todos os campos são opcionais: apenas os informados são alterados. "
                    + "Não altera a senha. **Perfis:** CLIENTE, DONO_RESTAURANTE.",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Usuário atualizado",
            content = @Content(mediaType = "application/json",
                    examples = @ExampleObject(value = EXEMPLO_USUARIO)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(mediaType = "application/problem+json",
                    examples = @ExampleObject(value = """
                            {
                              "type": "http://localhost:8080/erros/validacao",
                              "title": "Erro de validação",
                              "status": 400,
                              "detail": "Um ou mais campos possuem valores inválidos.",
                              "instance": "/api/v1/usuario",
                              "errors": { "login": "O login deve ter entre 3 e 50 caracteres." }
                            }""")))
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/AcessoNegado")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflito")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/ErroInterno")
    ResponseEntity<UsuarioResponse> atualizar(
            @Parameter(hidden = true) Usuario usuario,
            UsuarioPatchRequest request
    );

    @Operation(
            summary = "Exclui a conta do usuário logado",
            description = "Exclui a conta e os dados do usuário. Depois da exclusão, o mesmo token "
                    + "passa a retornar 401 `sessao-invalida`. **Perfis:** CLIENTE, DONO_RESTAURANTE.",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER)
    )
    @ApiResponse(responseCode = "204", description = "Usuário excluído, sem corpo")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/NaoAutenticado")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/AcessoNegado")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/ErroInterno")
    ResponseEntity<Void> excluir(@Parameter(hidden = true) Usuario usuario);

    String EXEMPLO_USUARIO_INLINE = """
        {
          "id": 1,
          "nome": "Lucas Yamamoto",
          "email": "lucas@email.com",
          "login": "lucas123",
          "tipoUsuario": "CLIENTE",
          "endereco": {
            "cep": "06010-000",
            "cidade": "Osasco",
            "rua": "Rua das Flores",
            "numero": "123",
            "complemento": "Apartamento 10"
          }
        }""";

    String EXEMPLO_USUARIO = EXEMPLO_USUARIO_INLINE;

    String EXEMPLO_PAGINA = "{\"content\": [" + EXEMPLO_USUARIO_INLINE + "], "
            + "\"empty\": false, \"first\": true, \"last\": true, "
            + "\"number\": 0, \"numberOfElements\": 1, "
            + "\"pageable\": {\"offset\": 0, \"pageNumber\": 0, \"pageSize\": 10, \"paged\": true, "
            + "\"sort\": {\"empty\": false, \"sorted\": true, \"unsorted\": false}, "
            + "\"unpaged\": false}, "
            + "\"size\": 10, "
            + "\"sort\": {\"empty\": false, \"sorted\": true, \"unsorted\": false}, "
            + "\"totalElements\": 1, \"totalPages\": 1}";
}