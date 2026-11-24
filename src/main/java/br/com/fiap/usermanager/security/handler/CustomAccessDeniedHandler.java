package br.com.fiap.usermanager.security.handler;

import br.com.fiap.usermanager.exception.ProblemDetailFactory;
import br.com.fiap.usermanager.exception.TipoErro;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;
    private final ProblemDetailFactory factory;

    public CustomAccessDeniedHandler(ObjectMapper objectMapper, ProblemDetailFactory factory) {
        this.objectMapper = objectMapper;
        this.factory = factory;
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException ex
    ) throws IOException {

        ProblemDetail problem = factory.criar(TipoErro.ACESSO_NEGADO, request);

        response.setStatus(problem.getStatus());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(response.getOutputStream(), problem);
    }
}