package br.com.fiap.usermanager.exception;

import org.springframework.http.HttpStatus;

import java.net.URI;

public enum TipoErro {
    //status, detail, titulo, slug
    VALIDACAO(HttpStatus.BAD_REQUEST, "Um ou mais campos possuem valores inválidos.", "Erro de validação", "validacao"),
    EMAIL_DUPLICADO(HttpStatus.CONFLICT, "Este email já está em uso.", "Email já cadastrado", "email-duplicado"),
    LOGIN_DUPLICADO(HttpStatus.CONFLICT, "Este login já está em uso.", "Login já cadastrado", "login-duplicado"),
    CREDENCIAIS_INVALIDAS(HttpStatus.UNAUTHORIZED, "Login ou senha inválidos.", "Falha na autenticação", "credenciais-invalidas"),
    NAO_AUTENTICADO(HttpStatus.UNAUTHORIZED, "Autenticação necessária para acessar este recurso.", "Não autenticado", "nao-autenticado"),
    ACESSO_NEGADO(HttpStatus.FORBIDDEN, "Você não possui permissão para acessar este recurso.", "Acesso negado", "acesso-negado"),
    CONFLITO_DE_DADOS(HttpStatus.CONFLICT, "Já existe um registro com os dados únicos informados.", "Conflito de dados", "conflito-de-dados"),
    DADOS_INVALIDOS(HttpStatus.BAD_REQUEST, "Um ou mais dados informados são inválidos ou estão incompletos.", "Dados inválidos ou incompletos", "dados-invalidos"),
    VIOLACAO_INTEGRIDADE(HttpStatus.BAD_REQUEST, "Violação de restrição no banco de dados.", "Violação de integridade de dados", "violacao-integridade"),
    USUARIO_NAO_ENCONTRADO(HttpStatus.NOT_FOUND, "Nenhum usuário encontrado com os dados informados.", "Usuário não encontrado", "usuario-nao-encontrado"),
    SENHA_ATUAL_INCORRETA(HttpStatus.BAD_REQUEST, "A senha atual informada está incorreta.", "Senha atual incorreta", "senha-atual-incorreta"),
    SENHA_IGUAL_ATUAL(HttpStatus.BAD_REQUEST, "A nova senha deve ser diferente da atual.", "Senha inválida", "senha-igual-atual"),
    SESSAO_INVALIDA(HttpStatus.UNAUTHORIZED, "Sua sessão é inválida ou expirou. Faça login novamente.", "Sessão inválida", "sessao-invalida"),
    ERRO_INTERNO(HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro inesperado. Tente novamente mais tarde.", "Erro interno", "erro-interno");

    private static final String BASE_URI = "http://localhost:8080/erros/";

    private final HttpStatus status;
    private final String detail;
    private final String titulo;
    private final String slug;

    TipoErro(HttpStatus status, String detail, String titulo, String slug) {
        this.status = status;
        this.detail = detail;
        this.titulo = titulo;
        this.slug = slug;
    }

    public HttpStatus status() {
        return status;
    }

    public String detail() {
        return detail;
    }

    public String titulo() {
        return titulo;
    }

    public URI uri() {
        return URI.create(BASE_URI + slug);
    }
}