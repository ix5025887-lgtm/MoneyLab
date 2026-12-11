package dev.projetoicaro.moneyLab.model.Contas;

import dev.projetoicaro.moneyLab.exception.SaldoInsuficienteException;
import dev.projetoicaro.moneyLab.interfaces.Rentavel;
import dev.projetoicaro.moneyLab.model.Usuario;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("POUPANCA")
public class contaPoupanca extends Conta implements Rentavel {

    public static final BigDecimal TAXA_POUPANCA_ANUAL = new BigDecimal("6.17"); // % ao ano (simulação)

    public contaPoupanca(Usuario usuario, String nome, BigDecimal saldoInicial) {
        super(usuario, nome, saldoInicial);
    }

    protected contaPoupanca() {
    }

    // nunca fica negativa
    @Override
    public void sacar(BigDecimal valor) {
        if (valor.compareTo(getSaldo()) > 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente: a conta poupança não pode ficar negativa.");
        } else {setSaldo(getSaldo().subtract(valor));}
    }

    @Override
    public TipoConta getTipo() { return TipoConta.POUPANCA; }

    @Override
    public BigDecimal calcularRendimentoProjetado(int meses) {
        return Rentavel.jurosCompostos(getSaldo(), TAXA_POUPANCA_ANUAL, meses);
    }

    @Override
    public String getOrigem() { return "CONTA_POUPANCA"; }

    @Override
    public String getTipoRentavel() { return "POUPANCA"; }

    @Override
    public BigDecimal getValorAtual() { return getSaldo(); }

    @Override
    public BigDecimal getTaxaRendimentoAnual() { return TAXA_POUPANCA_ANUAL; }
}
