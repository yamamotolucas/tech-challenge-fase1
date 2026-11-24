package br.com.fiap.usermanager.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Um ou mais campos possuem valores inválidos."
        );

        problem.setTitle("Erro de validação");
        problem.setProperty("errors", errors);
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setType(URI.create("about:blank"));

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(problem);
    }


    @ExceptionHandler(EmailDuplicadoException.class)
    public ProblemDetail handleEmailDuplicado(EmailDuplicadoException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Email já cadastrado");
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }

    @ExceptionHandler(LoginDuplicadoException.class)
    public ProblemDetail handleEmailDuplicado(LoginDuplicadoException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Login já cadastrado");
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Login ou senha inválidos."
        );
        problem.setTitle("Falha na autenticação");
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setType(URI.create("about:blank"));
        return problem;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException ex, HttpServletRequest request) {
        String rootMessage = ex.getMostSpecificCause().getMessage();
        String lower = rootMessage != null ? rootMessage.toLowerCase() : "";

        HttpStatus status;
        String title;
        String detail;

        if (lower.contains("duplicate entry")) {
            status = HttpStatus.CONFLICT;
            title = "Conflito de dados";
            detail = "Já existe um registro com os dados únicos informados.";
        } else if (lower.contains("cannot be null") || lower.contains("data truncation") || lower.contains("foreign key constraint fails")) {
            status = HttpStatus.BAD_REQUEST;
            title = "Dados inválidos ou incompletos";
            detail = rootMessage;
        } else {
            status = HttpStatus.BAD_REQUEST;
            title = "Violação de integridade de dados";
            detail = rootMessage != null ? rootMessage : "Violação de restrição no banco de dados.";
        }

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setType(URI.create("about:blank"));
        return problem;
    }

}
