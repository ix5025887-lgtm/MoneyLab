package dev.projetoicaro.moneyLab.exception;

// 422: saque maior que o saldo (ou que o limite do cheque especial)
public class SaldoInsuficienteException extends RuntimeException {
    public SaldoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
