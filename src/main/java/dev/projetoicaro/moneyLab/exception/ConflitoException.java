package dev.projetoicaro.moneyLab.exception;

// 409: e-mail já cadastrado, conta com lançamentos...
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
