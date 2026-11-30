package br.com.fiap.usermanager.security.handler;

import br.com.fiap.usermanager.exception.ProblemDetailFactory;
import br.com.fiap.usermanager.exception.SessaoInvalidaException;
import br.com.fiap.usermanager.exception.TipoErro;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;


@Component
public class CustomAuthenticationHandler implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;
    private final ProblemDetailFactory factory;

    public CustomAuthenticationHandler(ObjectMapper objectMapper, ProblemDetailFactory factory) {
        this.objectMapper = objectMapper;
        this.factory = factory;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException ex) throws IOException {

        boolean sessaoInvalida = request.getAttribute("auth.erro") instanceof SessaoInvalidaException;
        TipoErro tipo = sessaoInvalida ? TipoErro.SESSAO_INVALIDA : TipoErro.NAO_AUTENTICADO;

        ProblemDetail problem = factory.criar(tipo, request);

        response.setStatus(problem.getStatus());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), problem);
    }
}