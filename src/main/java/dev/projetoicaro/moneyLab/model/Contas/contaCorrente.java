package dev.projetoicaro.moneyLab.model.Contas;

import dev.projetoicaro.moneyLab.exception.SaldoInsuficienteException;
import dev.projetoicaro.moneyLab.model.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("CORRENTE")
public class contaCorrente extends Conta {

    @Column(precision = 12, scale = 2)
    private BigDecimal limiteChequeEspecial = BigDecimal.ZERO;

    public contaCorrente(Usuario usuario, String nome, BigDecimal saldoInicial, BigDecimal limiteChequeEspecial) {
        super(usuario, nome, saldoInicial);
        this.limiteChequeEspecial = limiteChequeEspecial;
    }

    protected contaCorrente() {
    }

    // pode ficar negativa até o limite do cheque especial
    @Override
    public void sacar(BigDecimal valor) {
        BigDecimal saldoParaUso = getSaldo().add(limiteChequeEspecial);
        if (valor.compareTo(saldoParaUso) > 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente: o valor passa do limite do cheque especial.");
        } else {setSaldo(getSaldo().subtract(valor));}
    }

    @Override
    public TipoConta getTipo() { return TipoConta.CORRENTE; }

    @Override
    public BigDecimal getLimiteChequeEspecial() { return limiteChequeEspecial; }
    public void setLimiteChequeEspecial(BigDecimal limiteChequeEspecial) { this.limiteChequeEspecial = limiteChequeEspecial; }

}
