package br.com.fiap.usermanager.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

import java.net.URI;

@Component
public class ProblemDetailFactory {

    public ProblemDetail criar(TipoErro tipo, HttpServletRequest request) {
        return criar(tipo, tipo.detail(), request);
    }

    public ProblemDetail criar(TipoErro tipo, String detail, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(tipo.status(), detail);
        problem.setTitle(tipo.titulo());
        problem.setType(tipo.uri());
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}