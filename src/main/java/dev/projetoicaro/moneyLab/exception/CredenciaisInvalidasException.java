package dev.projetoicaro.moneyLab.exception;

// 401: e-mail ou senha errados no login
public class CredenciaisInvalidasException extends RuntimeException {
    public CredenciaisInvalidasException(String mensagem) {
        super(mensagem);
    }
}
