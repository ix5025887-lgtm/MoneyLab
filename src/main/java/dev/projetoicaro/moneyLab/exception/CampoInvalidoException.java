package dev.projetoicaro.moneyLab.exception;

// 400: um campo específico está errado (ex.: contaId de outro usuário)
public class CampoInvalidoException extends RuntimeException {
    private final String campo;

    public CampoInvalidoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
