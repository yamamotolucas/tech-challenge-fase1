package br.com.fiap.usermanager.exception;

public class SenhaAtualIncorretaException extends RuntimeException {
    public SenhaAtualIncorretaException(String message) {
        super(message);
    }
}
