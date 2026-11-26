package br.com.fiap.usermanager.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final ProblemDetailFactory factory;
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    public GlobalExceptionHandler(ProblemDetailFactory factory) {
        this.factory = factory;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        ProblemDetail problem = factory.criar(TipoErro.VALIDACAO, request);
        problem.setProperty("errors", errors);
        return problem;
    }


    @ExceptionHandler(EmailDuplicadoException.class)
    public ProblemDetail handleEmailDuplicado(EmailDuplicadoException ex, HttpServletRequest request) {
        return factory.criar(TipoErro.EMAIL_DUPLICADO, request);
    }

    @ExceptionHandler(LoginDuplicadoException.class)
    public ProblemDetail handleLoginDuplicado(LoginDuplicadoException ex, HttpServletRequest request) {
        return factory.criar(TipoErro.LOGIN_DUPLICADO, request);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
        return factory.criar(TipoErro.CREDENCIAIS_INVALIDAS, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException ex,
                                                      HttpServletRequest request) {
        String rootMessage = ex.getMostSpecificCause().getMessage();
        String lower = rootMessage != null ? rootMessage.toLowerCase() : "";

        if (lower.contains("duplicate entry")) {
            return factory.criar(TipoErro.CONFLITO_DE_DADOS, request);
        }

        if (lower.contains("cannot be null")
                || lower.contains("data truncation")
                || lower.contains("foreign key constraint fails")) {
            return factory.criar(TipoErro.DADOS_INVALIDOS, request);
        }

        return factory.criar(TipoErro.VIOLACAO_INTEGRIDADE, request);
    }

    @ExceptionHandler(UsuarioNaoEncontradoException.class)
    public ProblemDetail handleUsuarioNaoEncontrado(UsuarioNaoEncontradoException ex, HttpServletRequest request) {
        return factory.criar(TipoErro.USUARIO_NAO_ENCONTRADO, request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenerico(Exception ex, HttpServletRequest request) {
        log.error("Erro não tratado em {} {}", request.getMethod(), request.getRequestURI(), ex);
        return factory.criar(TipoErro.ERRO_INTERNO, request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleParametroAusente(MissingServletRequestParameterException ex,
                                                HttpServletRequest request) {
        return factory.criar(TipoErro.VALIDACAO, "O parâmetro '" + ex.getParameterName() + "' é obrigatório.", request);
    }

    @ExceptionHandler(SenhaAtualIncorretaException.class)
    public ProblemDetail handleSenhaAtualIncorreta(SenhaAtualIncorretaException ex, HttpServletRequest request) {
        return factory.criar(TipoErro.SENHA_ATUAL_INCORRETA, ex.getMessage(), request);
    }

    @ExceptionHandler(SenhaIgualAtualException.class)
    public ProblemDetail handleSenhaIgualAtual(SenhaIgualAtualException ex, HttpServletRequest request) {
        return factory.criar(TipoErro.SENHA_IGUAL_ATUAL, ex.getMessage(), request);
    }
}
