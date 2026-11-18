package br.com.fiap.usermanager.exception;

public class LoginDuplicadoException extends RuntimeException{
    public LoginDuplicadoException(String mensagem){
        super(mensagem);
    }
}
