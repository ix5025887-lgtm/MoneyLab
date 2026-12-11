package dev.projetoicaro.moneyLab.exception;

// 404: o recurso não existe ou é de outro usuário
public class NaoEncontradoException extends RuntimeException {
    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
