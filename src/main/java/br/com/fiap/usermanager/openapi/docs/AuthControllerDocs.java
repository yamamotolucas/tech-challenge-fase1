package br.com.fiap.usermanager.openapi.docs;

import br.com.fiap.usermanager.dto.login.LoginRequest;
import br.com.fiap.usermanager.dto.login.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Autenticação", description = "Login e emissão do token JWT")
public interface AuthControllerDocs {

    @Operation(
            summary = "Realiza login",
            description = "Valida login e senha e devolve o token JWT. Endpoint público."
    )
    @ApiResponse(responseCode = "200", description = "Login realizado com sucesso",
            content = @Content(mediaType = "application/json",
                    examples = @ExampleObject(value = """
                            { "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." }""")))
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(mediaType = "application/problem+json",
                    examples = @ExampleObject(name = "Campos obrigatórios", value = """
                        {
                          "type": "http://localhost:8080/erros/validacao",
                          "title": "Erro de validação",
                          "status": 400,
                          "detail": "Um ou mais campos possuem valores inválidos.",
                          "instance": "/api/v1/auth/login",
                          "errors": {
                            "login": "O login precisa ser informado.",
                            "senha": "A senha precisa ser informada."
                          }
                        }""")))
    @ApiResponse(responseCode = "401", description = "Login ou senha inválidos",
            content = @Content(mediaType = "application/problem+json",
                    examples = @ExampleObject(value = """
                            {
                              "type": "http://localhost:8080/erros/credenciais-invalidas",
                              "title": "Falha na autenticação",
                              "status": 401,
                              "detail": "Login ou senha inválidos.",
                              "instance": "/api/v1/auth/login"
                            }""")))
    @ApiResponse(responseCode = "500", ref = "#/components/responses/ErroInterno")
    ResponseEntity<LoginResponse> login(LoginRequest request);
}