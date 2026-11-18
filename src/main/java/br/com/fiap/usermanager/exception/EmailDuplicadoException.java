package br.com.fiap.usermanager.exception;

public class EmailDuplicadoException extends RuntimeException {
    public EmailDuplicadoException(String mensagem){
        super(mensagem);
    }
}
