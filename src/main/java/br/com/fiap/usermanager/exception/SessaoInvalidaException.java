package br.com.fiap.usermanager.exception;

import org.springframework.security.core.AuthenticationException;

public class SessaoInvalidaException extends AuthenticationException {
    public SessaoInvalidaException(String message) {
        super(message);
    }
}
